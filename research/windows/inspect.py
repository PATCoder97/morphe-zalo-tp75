#!/usr/bin/env python3
"""Read-only inventory of an extracted Zalo PC build. Never imports host JS or runs EXEs."""
import argparse
import hashlib
import json
from pathlib import Path, PurePosixPath
import re
import struct

SENTINEL = b"dL7pKGdnNz796PbbjQWNKmHXBZaB9tsX"
# Wire layout documented by electron/fuses src/config.ts and src/constants.ts.
FUSE_NAMES = (
    "RunAsNode", "EnableCookieEncryption", "EnableNodeOptionsEnvironmentVariable",
    "EnableNodeCliInspectArguments", "EnableEmbeddedAsarIntegrityValidation",
    "OnlyLoadAppFromAsar", "LoadBrowserProcessSpecificV8Snapshot",
    "GrantFileProtocolExtraPrivileges", "WasmTrapHandlers",
)
MARKERS = {
    "settings_menu": b'STR_SETTINGS_ACCOUNT_AND_SECURITY',
    "settings_container": b'id:"setting"',
    "settings_privacy": b'STR_SETTINGS_PRIVACY',
    "seen_direct": b'sendSeen', "seen_group": b'sendGroupSeen',
    "delivery": b'sendDelivered', "typing": b'typing',
    "external_links": b'openExternal', "native_call_process": b'ZaloCall.exe',
    "binary_update_api": b'/api/login/chkUpdate',
    "resource_update": b'downloadResource(){',
    "resource_update_checksum": b'this.updateInfo.sha2',
    "resource_update_metadata": b'update_meta.json',
    "attestation": b'zattest-get', "debug_policy": b'enforceDebugPolicy',
}


def sha256(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


class Asar:
    def __init__(self, path):
        self.path = path
        self.length = path.stat().st_size
        with path.open('rb') as stream:
            fixed = stream.read(16)
            if len(fixed) != 16:
                raise ValueError('Truncated ASAR header')
            size_size, header_size, pickle_size, json_size = struct.unpack('<4I', fixed)
            if (size_size != 4 or header_size != pickle_size + 4
                    or not 0 < json_size <= 32 * 1024 * 1024
                    or json_size > pickle_size - 4 or 8 + header_size > self.length):
                raise ValueError('Invalid ASAR header sizes')
            self.header_bytes = stream.read(json_size)
        self.base = 8 + header_size
        self.entries = {}
        self._walk(json.loads(self.header_bytes))
        self._validate_entries()

    def _walk(self, tree, prefix=''):
        for name, entry in tree['files'].items():
            if not name or '/' in name or '\\' in name or name in ('.', '..'):
                raise ValueError('Unsafe ASAR member name')
            path = prefix + name
            if 'files' in entry:
                self._walk(entry, path + '/')
            else:
                self.entries[path] = entry

    def _validate_entries(self):
        for name, entry in self.entries.items():
            if 'link' in entry:
                continue  # Inventory only; do not dereference archive links.
            size = entry['size']
            if type(size) is not int or size < 0:
                raise ValueError('Invalid member size: ' + name)
            if not entry.get('unpacked'):
                offset = int(entry['offset'])
                if offset < 0 or self.base + offset + size > self.length:
                    raise ValueError('Out-of-bounds member: ' + name)

    def read(self, name):
        entry = self.entries[name]
        if 'link' in entry:
            raise ValueError('Links are not read')
        if entry.get('unpacked'):
            root = Path(str(self.path) + '.unpacked').resolve()
            target = root.joinpath(*PurePosixPath(name).parts).resolve()
            if not target.is_relative_to(root):
                raise ValueError('Unpacked path escapes archive directory')
            data = target.read_bytes()
        else:
            with self.path.open('rb') as stream:
                stream.seek(self.base + int(entry['offset']))
                data = stream.read(entry['size'])
        if len(data) != entry['size']:
            raise ValueError('Member length mismatch: ' + name)
        return data


def inspect(app):
    archive = Asar(app / 'resources/app.asar')
    exe = app / 'Zalo.exe'
    binary = exe.read_bytes()
    sentinel = binary.find(SENTINEL)
    fuses = None
    if sentinel >= 0:
        at = sentinel + len(SENTINEL)
        version, count = binary[at:at + 2]
        wire = binary[at + 2:at + 2 + count]
        if version != 1 or len(wire) != count or count > len(FUSE_NAMES):
            raise ValueError('Unsupported Electron fuse layout')
        states = {0x30: False, 0x31: True, 0x72: 'removed', 0x90: 'inherit'}
        fuses = {name: states[value] for name, value in zip(FUSE_NAMES, wire)}
    package = json.loads(archive.read('package.json'))
    markers = {name: [] for name in MARKERS}
    integrity = {'verified': 0, 'without_hash': 0, 'links_skipped': 0, 'failures': []}
    for name, entry in archive.entries.items():
        if 'link' in entry:
            integrity['links_skipped'] += 1
            continue
        data = archive.read(name)
        check = entry.get('integrity')
        if check:
            if check['algorithm'] != 'SHA256':
                raise ValueError('Unsupported hash algorithm')
            valid = hashlib.sha256(data).hexdigest() == check['hash']
            block_size = check['blockSize']
            if type(block_size) is not int or block_size <= 0:
                raise ValueError('Invalid integrity block size')
            blocks = [hashlib.sha256(data[i:i + block_size]).hexdigest()
                      for i in range(0, len(data), block_size)]
            # Empty files may be represented with no blocks or one hash of empty bytes.
            expected = check['blocks']
            valid = valid and (blocks == expected or not data and expected == [hashlib.sha256(b'').hexdigest()])
            if valid:
                integrity['verified'] += 1
            else:
                integrity['failures'].append(name)
        else:
            integrity['without_hash'] += 1
        if name in ('bootstrap.js', 'debug-guard.js') or name.startswith(('main-dist/', 'pc-dist/')) and name.endswith('.js'):
            for label, term in MARKERS.items():
                position = data.find(term)
                if position >= 0:
                    markers[label].append({'file': name, 'count': data.count(term), 'first_byte_offset': position})
    header_hash = hashlib.sha256(archive.header_bytes).hexdigest()
    return {
        'app_version': package['version'], 'entry_point': package['main'],
        'exe_sha256': sha256(exe), 'asar_sha256': sha256(archive.path),
        'asar_bytes': archive.length, 'asar_header_json_sha256': header_hash,
        'asar_header_hash_found_in_exe': header_hash.encode() in binary,
        'electron_versions_in_binary': sorted(set(m.decode() for m in re.findall(rb'Electron/\d+\.\d+\.\d+', binary))),
        'fuses': fuses, 'asar_entries': len(archive.entries),
        'unpacked_entries': sum(bool(e.get('unpacked')) for e in archive.entries.values()),
        'integrity': integrity, 'markers': markers,
        'native_call_exe_present': (app / 'plugins/capture/ZaloCall.exe').is_file(),
        'attestation_exe_present': (app / 'ZaloAttest.exe').is_file(),
        'limitations': ['Static markers are candidate locations, not verified hooks.',
                       'No host code was executed, no login or UI/call behavior tested.',
                       'Hashes alone do not authenticate the publisher; verify Authenticode separately.'],
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('app_dir', type=Path, help='Extracted version directory containing Zalo.exe and resources/app.asar')
    parser.add_argument('--output', required=True, type=Path, help='JSON output outside the extracted app')
    args = parser.parse_args()
    if args.output.resolve().is_relative_to(args.app_dir.resolve()):
        parser.error('Output must be outside the inspected application directory')
    report = inspect(args.app_dir)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    print(f"Zalo {report['app_version']}: {report['asar_entries']} members; integrity failures: {len(report['integrity']['failures'])}")
    if report['integrity']['failures']:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
