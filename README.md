# TP75 Patches

Gói vá độc lập cho Zalo, tương thích với Morphe. Phiên bản **0.1.1** chỉ thêm dòng
**TP75 Settings** vào Cài đặt Zalo, sau Quyền riêng tư. Bấm vào mở hộp thông tin;
chưa thêm chặn quảng cáo, ghi âm, giữ tin thu hồi hoặc các tính năng khác.

Dòng TP75 dùng widget cài đặt native của Zalo, icon `zds_ic_setting_line_24`,
mũi tên phải native và màu icon từ theme Zalo; bỏ mũi tên ký tự của bản trước.
Nếu API widget hoặc tài nguyên Zalo không khớp, dòng TP75 không được thêm để
tránh làm lỗi màn Cài đặt. Chưa xác minh giao diện trên thiết bị thật.

**Bản thử nghiệm: đã build/kiểm tra bundle, chưa patch APK Zalo thật hoặc chạy trên Android.**
Chỉ khai báo Zalo **26.11.01 ARM64**, versionCode **261101901**, Android **10+**.
Gói chưa ký chữ ký bundle. Không phải bản phát hành của MorpheApp hoặc Zalo.

## Thêm vào Morphe

[➕ Thêm TP75 Patches vào Morphe](https://morphe.software/add-source?github=PATCoder97/morphe-zalo-tp75)

Hoặc vào phần nguồn bản vá của Morphe và thêm URL repository:

```text
https://github.com/PATCoder97/morphe-zalo-tp75
```

Nếu phiên bản Manager yêu cầu URL JSON, dùng:

```text
https://raw.githubusercontent.com/PATCoder97/morphe-zalo-tp75/main/patches-bundle.json
```

[Download `.mpp`](https://github.com/PATCoder97/morphe-zalo-tp75/releases/download/v0.1.1/tp75-patches-0.1.1.mpp)
· [SHA-256](https://github.com/PATCoder97/morphe-zalo-tp75/releases/download/v0.1.1/tp75-patches-0.1.1.mpp.sha256)
· [Release v0.1.1](https://github.com/PATCoder97/morphe-zalo-tp75/releases/tag/v0.1.1)

Metadata nguồn nằm ở [patches-bundle.json](patches-bundle.json); danh mục nằm ở
[patches-list.json](patches-list.json). Link nguồn không đồng nghĩa đã được đưa vào
trang danh mục cộng đồng của Morphe hoặc được MorpheApp kiểm duyệt.

Nếu nguồn đang báo “Chưa có tên / Không thể tải gói vá”, bấm **Tải lại** trên
nguồn. Metadata đã sửa ngày 29/11/2026 để khớp bộ đọc ngày của Morphe; nhánh `dev`
cũng cung cấp bản thử 0.1.1 khi bật **Bản vá phát hành trước**. Hiện hai nhánh cùng
trỏ một bản thử đã kiểm tra, không có bản ổn định đã kiểm thử Android.

## Kiểm thử trên thiết bị

1. Chuẩn bị APK/APKM Zalo gốc đúng phiên bản/kiến trúc, dữ liệu thử đã sao lưu.
2. Thêm nguồn hoặc nhập `.mpp`, chọn **TP75 Settings**, patch APK/APKM gốc.
3. Cài bản thử; vào Cá nhân → Cài đặt → TP75 Settings. Hộp thông tin phải mở/đóng được.
4. Ra/vào màn hình nhiều lần: chỉ có một dòng TP75; thử sáng/tối, cỡ chữ lớn và Việt/Anh.
5. Các mục cài đặt gốc, chat/gọi/thông báo phải vẫn hoạt động. Nếu fingerprint hoặc
   mẫu thư viện native không khớp, dừng và giữ log, không ép áp dụng.

Các bước trên là tiêu chí nghiệm thu, **chưa có kết quả chạy trên thiết bị**.
Bundle không chứa APK Zalo. Bản Zalo được ký lại có thể cần gỡ bản đã cài; kiểm tra
sao lưu trước khi thực hiện theo hướng dẫn của trình cài.

## Build từ mã nguồn

Cần Python **3.9+**, JDK **17+**, Android SDK platform **android-36**, build-tools
**36.0.0**. Cấu hình `JAVA_HOME` và `ANDROID_HOME` đến các công cụ đã cài, rồi chạy:

```bash
python3 scripts/build.py
```

Kiểm tra metadata bằng đúng bộ đọc ngày Java mà Morphe sử dụng:

```bash
python3 scripts/check-source.py
python3 scripts/check-source.py --remote
```

Lệnh `--remote` kiểm cả `main`/`dev`, danh mục và SHA-256 của `.mpp` tải công khai.
Khi cập nhật nguồn cần kiểm tra cả hai nhánh; `created_at` là thời gian UTC theo
định dạng `YYYY-MM-DDTHH:MM:SS` không có offset/đuôi `Z` như serializer Morphe yêu cầu.

Script xác minh/tải Kotlin Compiler **2.4.21** và Morphe Desktop **2.4.0** all-JAR
qua URL/SHA-256 ghim sẵn vào thư mục kế bên repo `../downloads/build-tools/`.
Desktop JAR cung cấp compile classpath patcher **2.6.0**; D8 lấy từ Android SDK.
Compile dùng Kotlin language/API **2.2**, JVM **11**, D8 min API **26**. Target Zalo
vẫn yêu cầu API 29. Không cần PAT GitHub Packages.

Output: `build/libs/tp75-patches-0.1.1.mpp`, checksum và `build/build-info.json`.
Script chạy kiểm tra native pattern/rejection, nạp bundle bằng Morphe trên JVM,
kiểm đúng một patch hiển thị, dependency ẩn và hai phần DEX. Nó không thay thế
kiểm thử trên Android. Dependency công cụ không được đóng vào `.mpp`.

## Nguồn gốc và kiểm tra an toàn

- [Hook menu](patches/src/main/kotlin/tp75/patches/zalo/Tp75SettingsPatch.kt)
- [Extension giao diện](extensions/extension/src/main/java/tp75/extension/zalo/Tp75Settings.java)
- [Tương thích signer native](patches/src/main/kotlin/tp75/patches/zalo/NativeSignaturePatch.kt)
- [Build script](scripts/build.py) · [Kiểm tra](tests/Checks.kt)
- [Rà soát bảo mật](docs/security-review.md) · [Đối chiếu rebuild](docs/rebuild-result.json)
- [GPLv3](LICENSE) · [NOTICE](NOTICE) · [Mã bên thứ ba](THIRD-PARTY-NOTICES.md)

Chỉ fingerprint/hook và thuật toán signer native được lấy từ Nezumi v1.8.1.
Không chép nguyên extension/bundle của bốn nguồn tham khảo. Patch ẩn thay một word
ARM64 4 byte để bỏ qua một kiểm tra signer; chỉ áp dụng khi nhận diện đúng mẫu.
Không thêm quyền, gọi mạng, đọc hội thoại, logger hoặc tính năng Drive vào extension TP75.

Không khẳng định an toàn tuyệt đối: chưa quét antivirus, kiểm tra lưu lượng, APK
Zalo thật hoặc mọi dependency của công cụ build. Chưa có tự động phát hành/cập nhật.
