#!/usr/bin/env python3
"""Build a small Morphe-compatible MPP using pinned public compiler downloads."""
from pathlib import Path
import hashlib
import json
import os
import shutil
import subprocess
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT.parent / "downloads/build-tools"
BUILD = ROOT / "build"
VERSION = "0.7.0"
DOWNLOADS = [
    ("morphe-desktop-2.4.0-all.jar",
     "https://github.com/MorpheApp/morphe-desktop/releases/download/v2.4.0/morphe-desktop-2.4.0-all.jar",
     "d5f75c05e6c84731dc18faa658810a3ed49ab32d60b756da8503432e78cf1477"),
    ("kotlin-compiler-2.4.21.zip",
     "https://github.com/JetBrains/kotlin/releases/download/v2.4.21/kotlin-compiler-2.4.21.zip",
     "7cc140e76daf416a0424a5557f99afd7ca89ebd463ea1101261e3e01c33e75cd"),
]


def run(*args):
    subprocess.run([str(a) for a in args], cwd=ROOT, check=True)


def write_zip(path, entries):
    with zipfile.ZipFile(path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        for name, data in sorted(entries.items()):
            entry = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            entry.compress_type = zipfile.ZIP_DEFLATED
            entry.external_attr = 0o644 << 16
            archive.writestr(entry, data)


def main():
    sdk_var = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk_var:
        raise SystemExit("Set ANDROID_HOME to an Android SDK with platform android-36 and build-tools 36.0.0.")
    sdk = Path(sdk_var)
    android = sdk / "platforms/android-36/android.jar"
    d8 = sdk / "build-tools/36.0.0/lib/d8.jar"
    java_home = os.environ.get("JAVA_HOME")
    suffix = ".exe" if os.name == "nt" else ""
    java = str(Path(java_home) / ("bin/java" + suffix)) if java_home else shutil.which("java")
    javac = str(Path(java_home) / ("bin/javac" + suffix)) if java_home else shutil.which("javac")
    if not java or not javac or not android.is_file() or not d8.is_file():
        raise SystemExit("JDK 17+ (java and javac), Android platform 36 and build-tools 36.0.0 are required.")
    TOOLS.mkdir(parents=True, exist_ok=True)
    for name, url, digest in DOWNLOADS:
        dest = TOOLS / name
        if not dest.is_file():
            with urllib.request.urlopen(url, timeout=120) as response:
                data = response.read()
            if hashlib.sha256(data).hexdigest() != digest:
                raise SystemExit("Download checksum mismatch: " + name)
            dest.write_bytes(data)
        if hashlib.sha256(dest.read_bytes()).hexdigest() != digest:
            raise SystemExit("Cached tool checksum mismatch: " + name)
    compiler_root = TOOLS / "kotlin-2.4.21"
    with zipfile.ZipFile(TOOLS / DOWNLOADS[1][0]) as archive:
        for entry in archive.infolist():
            if not (compiler_root / entry.filename).resolve().is_relative_to(compiler_root.resolve()):
                raise SystemExit("Unsafe compiler archive path")
        archive.extractall(compiler_root)
    compiler = compiler_root / "kotlinc/lib"
    host = TOOLS / DOWNLOADS[0][0]
    for folder in ["extension-classes", "patch-classes", "test-classes", "extension-dex", "patch-dex", "libs"]:
        if folder != "libs" and (BUILD / folder).exists():
            shutil.rmtree(BUILD / folder)
        (BUILD / folder).mkdir(parents=True, exist_ok=True)
    # No dependency is merged into the extension; javac only sees Android's API stubs.
    java_sources = sorted((ROOT / "extensions/extension/src/main/java").rglob("*.java"))
    run(javac, "--release", "11", "-encoding", "UTF-8", "-classpath", android,
        "-d", BUILD / "extension-classes", *java_sources)
    run(javac, "--release", "11", "-classpath", BUILD / "extension-classes",
        "-d", BUILD / "test-classes", ROOT / "tests/RecordingChecks.java", ROOT / "tests/IconPaletteChecks.java",
        ROOT / "tests/AdPolicyChecks.java", ROOT / "tests/ChatChecks.java")
    run(java, "-cp", os.pathsep.join([str(BUILD / "test-classes"), str(BUILD / "extension-classes")]),
        "RecordingChecks")
    run(java, "-cp", os.pathsep.join([str(BUILD / "test-classes"), str(BUILD / "extension-classes")]),
        "IconPaletteChecks")
    run(java, "-cp", os.pathsep.join([str(BUILD / "test-classes"), str(BUILD / "extension-classes")]),
        "AdPolicyChecks")
    run(java, "-cp", os.pathsep.join([str(BUILD / "test-classes"), str(BUILD / "extension-classes")]),
        "ChatChecks")
    ext_jar = BUILD / "extension.jar"
    write_zip(ext_jar, {f.relative_to(BUILD / "extension-classes").as_posix(): f.read_bytes()
                       for f in (BUILD / "extension-classes").rglob("*.class")})
    run(java, "-cp", d8, "com.android.tools.r8.D8", "--release", "--min-api", "26",
        "--lib", android, "--output", BUILD / "extension-dex", ext_jar)
    sources = sorted((ROOT / "patches/src/main/kotlin").rglob("*.kt"))
    compile_cmd = [java, "-cp", str(compiler / "*"), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
                   "-no-stdlib", "-no-reflect", "-jvm-target", "11", "-Xcontext-parameters",
                   "-language-version", "2.2", "-api-version", "2.2",
                   "-classpath", host]
    run(*compile_cmd, "-d", BUILD / "patch-classes", *sources)
    entries = {f.relative_to(BUILD / "patch-classes").as_posix(): f.read_bytes()
               for f in (BUILD / "patch-classes").rglob("*") if f.is_file()}
    entries["extensions/extension.mpe"] = (BUILD / "extension-dex/classes.dex").read_bytes()
    # Jar manifest lines use CRLF and a final blank line.
    entries["META-INF/MANIFEST.MF"] = ("\r\n".join([
        "Manifest-Version: 1.0", "Name: TP75 Patches", "Version: " + VERSION,
        "Description: TP75 settings entry for Zalo", "Author: TP75",
        "License: GPLv3 with upstream NOTICE", "Patcher-Version: 2.6.0", "", ""
    ])).encode()
    entries["META-INF/LICENSE"] = (ROOT / "LICENSE").read_bytes()
    entries["META-INF/NOTICE"] = (ROOT / "NOTICE").read_bytes()
    entries["META-INF/THIRD-PARTY-NOTICES.md"] = (ROOT / "THIRD-PARTY-NOTICES.md").read_bytes()
    classes_jar = BUILD / "patches.jar"
    write_zip(classes_jar, entries)
    run(java, "-cp", d8, "com.android.tools.r8.D8", "--release", "--min-api", "26",
        "--lib", android, "--classpath", host, "--output", BUILD / "patch-dex", classes_jar)
    for f in (BUILD / "patch-dex").glob("*.dex"):
        entries[f.name] = f.read_bytes()
    output = BUILD / f"libs/tp75-patches-{VERSION}.mpp"
    write_zip(output, entries)
    test_sources = sorted((ROOT / "tests").rglob("*.kt"))
    run(*compile_cmd, "-d", BUILD / "test-classes", *sources, *test_sources)
    run(java, "-cp", os.pathsep.join([str(BUILD / "test-classes"), str(host)]),
        "tp75.patches.zalo.ChecksKt", output)
    digest = hashlib.sha256(output.read_bytes()).hexdigest()
    output.with_suffix(".mpp.sha256").write_text(digest + "  " + output.name + "\n")
    (BUILD / "build-info.json").write_text(json.dumps({
        "bundle": output.name, "sha256": digest, "patcher_version": "2.6.0",
        "kotlin_compiler": "2.4.21", "kotlin_language_version": "2.2",
        "android_platform": 36, "build_tools": "36.0.0",
        "signed": False, "device_tested": False,
    }, indent=2) + "\n")
    print("Built and checked:", output, "SHA-256:", digest)


if __name__ == "__main__":
    main()
