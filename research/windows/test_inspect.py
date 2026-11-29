"""Fixtures contain our own bytes only; never execute Zalo code."""
import hashlib
import importlib.util
import json
from pathlib import Path
import struct
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('pc_inspect', Path(__file__).with_name('inspect.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


def fixture(root, *, bad_hash=False, bad_offset=False, bad_name=False):
    data = [b'{"version":"test","main":"bootstrap.js"}', b'enforceDebugPolicy; sendSeen;']
    entries = {}
    offset = 0
    for name, content in zip(('package.json', '../escape' if bad_name else 'bootstrap.js'), data):
        digest = hashlib.sha256(content).hexdigest()
        entries[name] = {'size': len(content), 'offset': str(offset + (10000 if bad_offset else 0)),
                         'integrity': {'algorithm': 'SHA256', 'hash': '0' * 64 if bad_hash else digest,
                                       'blockSize': 4194304, 'blocks': [digest]}}
        offset += len(content)
    header = json.dumps({'files': entries}).encode()
    padding = b'\x00' * (-len(header) % 4)
    pickle_size = 4 + len(header) + len(padding)
    asar = struct.pack('<4I', 4, pickle_size + 4, pickle_size, len(header)) + header + padding + b''.join(data)
    (root / 'resources').mkdir()
    archive = root / 'resources/app.asar'
    archive.write_bytes(asar)
    (root / 'Zalo.exe').write_bytes(b'fixture-not-an-executable' + module.SENTINEL + b'\x01\x09010011011' + hashlib.sha256(header).hexdigest().encode())
    return archive


class InspectorChecks(unittest.TestCase):
    def test_read_only_inventory_and_fuses(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            archive = fixture(root)
            before = {p: module.sha256(p) for p in root.rglob('*') if p.is_file()}
            result = module.inspect(root)
            self.assertEqual(result['integrity']['verified'], 2)
            self.assertFalse(result['integrity']['failures'])
            self.assertTrue(result['fuses']['EnableEmbeddedAsarIntegrityValidation'])
            self.assertTrue(result['fuses']['OnlyLoadAppFromAsar'])
            self.assertFalse(result['fuses']['RunAsNode'])
            self.assertTrue(result['asar_header_hash_found_in_exe'])
            self.assertEqual(result['markers']['debug_policy'][0]['file'], 'bootstrap.js')
            self.assertEqual(module.Asar(archive).read('bootstrap.js'), b'enforceDebugPolicy; sendSeen;')
            self.assertEqual(before, {p: module.sha256(p) for p in root.rglob('*') if p.is_file()})

    def test_modified_payload_is_reported(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            fixture(root, bad_hash=True)
            self.assertEqual(module.inspect(root)['integrity']['failures'], ['package.json', 'bootstrap.js'])

    def test_out_of_bounds_and_traversal_rejected(self):
        for flag in ('bad_offset', 'bad_name'):
            with self.subTest(flag=flag), tempfile.TemporaryDirectory() as folder:
                path = fixture(Path(folder), **{flag: True})
                with self.assertRaises(ValueError):
                    module.Asar(path)

    def test_truncated_header_rejected(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / 'bad.asar'
            path.write_bytes(b'bad')
            with self.assertRaises(ValueError):
                module.Asar(path)

    def test_unpacked_symlink_outside_root_rejected(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            path = fixture(root)
            archive = module.Asar(path)
            archive.entries['bootstrap.js'] = {'size': 1, 'unpacked': True}
            unpacked = Path(str(path) + '.unpacked')
            unpacked.mkdir()
            external = root / 'external.txt'
            external.write_bytes(b'x')
            (unpacked / 'bootstrap.js').symlink_to(external)
            with self.assertRaises(ValueError):
                archive.read('bootstrap.js')


if __name__ == '__main__':
    unittest.main()
