#!/usr/bin/env python3
"""Validate source metadata locally, or its public main/dev endpoints and assets."""
from pathlib import Path
import concurrent.futures
import hashlib
import json
import os
import shutil
import subprocess
import sys
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
RAW = "https://raw.githubusercontent.com/PATCoder97/morphe-zalo-tp75/"
SHA256 = "61d7f4921dffb82f39e51fa4c54b0b45be1b4c8c649fed53df1ef8a039100653"


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "TP75-source-validation"})
    with urllib.request.urlopen(request, timeout=45) as response:
        return response.read()


def main():
    home = os.environ.get("JAVA_HOME")
    java = str(Path(home) / "bin" / ("java.exe" if os.name == "nt" else "java")) if home else shutil.which("java")
    if not java:
        raise SystemExit("JDK 17+ required to check Morphe's actual Java date parser")
    local = json.loads((ROOT / "patches-bundle.json").read_text())
    catalog = json.loads((ROOT / "patches-list.json").read_text())
    assert local["version"] == catalog["version"] == "0.8.0"
    assert {p["name"] for p in catalog["patches"]} == {"Cài đặt TP75", "Tự động ghi âm cuộc gọi",
        "Ẩn quảng cáo Tin nhắn", "Ẩn quảng cáo Nhật ký", "Ẩn đề xuất Zalo Video", "Lọc thông báo Nhật ký và Video",
        "Ẩn hộp Doanh nghiệp", "Ẩn hộp Media", "Ẩn trạng thái đang soạn tin", "Gửi ảnh chất lượng gốc",
        "Mở liên kết bằng trình duyệt ngoài", "Ẩn trạng thái đã xem", "Nhân bản ứng dụng"}
    assert catalog["patches"][0]["name"] == "Cài đặt TP75"
    manifests = {"local": local}
    if "--remote" in sys.argv[1:]:
        with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
            for branch, data in zip(["main", "dev"], pool.map(fetch, [RAW + b + "/patches-bundle.json" for b in ["main", "dev"]])):
                manifests[branch] = json.loads(data)
        assert manifests["main"] == manifests["dev"] == local
        for branch in ["main", "dev"]:
            assert json.loads(fetch(RAW + branch + "/patches-list.json")) == catalog
        assert hashlib.sha256(fetch(local["download_url"])).hexdigest() == SHA256
        print("PASS anonymous main/dev manifests, catalogs and audited release SHA-256")
    for name, manifest in manifests.items():
        assert manifest["download_url"].startswith("https://github.com/PATCoder97/morphe-zalo-tp75/releases/download/")
        subprocess.run([java, str(ROOT / "tests/SourceManifestChecks.java"), manifest["created_at"]], check=True)
        print("PASS source:", name)


if __name__ == "__main__":
    main()
