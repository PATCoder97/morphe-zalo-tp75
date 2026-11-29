# TP75 Patches

Gói vá độc lập cho Zalo, tương thích với Morphe. Phiên bản **0.8.0** có:

- **Cài đặt TP75**: trang native `BaseSettingView` cùng stack điều hướng Zalo,
  dùng header/Back/scroll/insets của host. Dòng, subtitle, switch, tiêu đề nhóm
  và separator được inflate từ XML Tin nhắn gốc, không vẽ Dialog hoặc switch riêng.
- Dòng TP75 bên ngoài cũng inflate từ layout cài đặt gốc; bật divider native dưới
  Quyền riêng tư và không thêm gạch dưới TP75. [Phân tích nguyên nhân và bố cục](docs/settings-appearance.md).
- **Quảng cáo và đề xuất**: bốn công tắc riêng cho quảng cáo Tin nhắn, quảng cáo
  Nhật ký, đề xuất Zalo Video và thông báo quảng bá Story/Video. Mặc định bật nếu
  đã chọn patch tương ứng trong Morphe. [Hướng dẫn và nghiệm thu](docs/ads-and-settings.md).
  [Mẫu bố cục và giới hạn xác minh](docs/settings-appearance.md).
- **Tiện ích từ Nezumi**: ẩn hộp Doanh nghiệp, ẩn hộp Media và ẩn trạng thái đang
  soạn tin của mình; ba công tắc riêng, mặc định **tắt**. [Chi tiết và nghiệm thu](docs/nezumi-features.md).
- **Ảnh và liên kết**: gửi ảnh gốc với bộ chọn native; mở link bằng trình duyệt ngoài
  khi đồng thời chọn chế độ web trong Quyền riêng tư Zalo. Công tắc mới mặc định tắt.
- **Ẩn trạng thái đã xem**: giữ delivery ACK, có nút Đánh dấu đã xem để gửi chủ động.
  [Hướng dẫn bốn mục ảnh/link/soạn tin/đã xem](docs/photos-links-and-privacy.md).
- **Nhân bản ứng dụng**: tùy chọn khi vá trong Morphe, mặc định không chọn.
  Đặt gói/tên riêng (mặc định `com.zing.zalo.tp75` / `Zalo TP75`) để cài cạnh bản gốc,
  dùng tài khoản khác. [Hướng dẫn clone và giới hạn](docs/clone-package.md).
- Tên/mô tả 13 bản vá trong Morphe dùng tiếng Việt. Trang trong Zalo theo ngôn ngữ
  ứng dụng: Việt/Anh; nhãn menu tiếng Việt là **Cài đặt TP75**.
- **Tự động ghi âm cuộc gọi**: ghi cuộc gọi 1–1 sau khi kết nối nếu đã bật công tắc
  trong Cài đặt TP75. Mặc định **tắt**, lưu lựa chọn cục bộ qua lần mở ứng dụng.
- Khi đang ghi: logo Zalo trên màn gọi nhấp đỏ; dòng **REC mm:ss** nằm ngay dưới
  thời gian cuộc gọi (bố cục thoại/video như Nezumi), không đặt dưới logo/HD. Hết ghi thì
  khôi phục logo và bỏ REC. Màn thu nhỏ ngoài app không có overlay riêng.
- Tự dừng/lưu khi kết thúc; tắt công tắc khi đang ghi sẽ dừng và lưu đoạn đã thu.
  Bật lại khi cuộc gọi vẫn kết nối có thể bắt đầu đoạn ghi mới.
- Lưu **M4A** tại `Music/TP75Recordings`, chuyển đổi lỗi thì giữ **WAV** dự phòng.
  File mới dùng tên hiển thị cuộc gọi Zalo, chiều gọi và thời gian, ví dụ
  `Nguyễn_Văn_An_out_20261129_183000_123.m4a`; thiếu tên thì dùng `call_in/out`.
  Không có thư viện theo liên hệ, logger hoặc chức năng upload.

Nếu API widget/tài nguyên Zalo không khớp, dòng TP75 không được thêm để tránh làm
lỗi màn Cài đặt. Màu thực tế, độ rõ hai chiều và vị trí REC chưa được xác minh trên
điện thoại. [Hướng dẫn ghi âm và bài nghiệm thu](docs/call-recording.md).

**Bản thử nghiệm: đã build, kiểm JVM và thử áp 13 patch (có Clone) lên APK Zalo 26.11.01 ARM64 SDK24 có chữ ký xác minh. Chưa chạy UI trên Android.**
[Kết quả và phạm vi](docs/verification-0.8.0.json).
Chỉ khai báo Zalo **26.11.01 ARM64**, versionCode **261101901**, Android **10+**.
Gói chưa ký chữ ký bundle. Không phải bản phát hành của MorpheApp hoặc Zalo.

## Nghiên cứu Zalo PC Windows

Đã phân tích tĩnh bộ cài x64 26.11.20 từ nguồn chính thức: Electron/ASAR,
chữ ký VNG, menu cài đặt, integrity, cập nhật và tiến trình gọi native.
[Hồ sơ nghiên cứu và giới hạn](research/windows/README.md). **Chưa có bản vá PC**;
gói `.mpp` hiện tại chỉ dành cho Android.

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

[Download `.mpp`](https://github.com/PATCoder97/morphe-zalo-tp75/releases/download/v0.8.0/tp75-patches-0.8.0.mpp)
· [SHA-256](https://github.com/PATCoder97/morphe-zalo-tp75/releases/download/v0.8.0/tp75-patches-0.8.0.mpp.sha256)
· [Release v0.8.0](https://github.com/PATCoder97/morphe-zalo-tp75/releases/tag/v0.8.0)

Metadata nguồn nằm ở [patches-bundle.json](patches-bundle.json); danh mục nằm ở
[patches-list.json](patches-list.json). Link nguồn không đồng nghĩa đã được đưa vào
trang danh mục cộng đồng của Morphe hoặc được MorpheApp kiểm duyệt.

Nếu nguồn đang báo “Chưa có tên / Không thể tải gói vá”, bấm **Tải lại** trên
nguồn. Metadata đã sửa ngày 29/11/2026 để khớp bộ đọc ngày của Morphe; nhánh `dev`
cũng cung cấp bản thử 0.8.0 khi bật **Bản vá phát hành trước**. Hiện hai nhánh cùng
trỏ một bản thử đã kiểm tra, không có bản ổn định đã kiểm thử Android.

## Kiểm thử trên thiết bị

1. Chuẩn bị APK/APKM Zalo gốc đúng phiên bản/kiến trúc, dữ liệu thử đã sao lưu.
2. Thêm nguồn hoặc nhập `.mpp`, chọn bốn patch quảng cáo và **Tự động ghi âm cuộc gọi**
   nếu cần ghi âm, chọn thêm tiện ích Nezumi nếu cần (tự kéo theo **Cài đặt TP75**),
   patch APK/APKM gốc. Các công tắc tiện ích mới ban đầu tắt.
   Trang TP75 chỉ hiện công tắc cho các patch đã chọn.
3. Cài bản thử; vào Cá nhân → Cài đặt → Cài đặt TP75, vào trang riêng có nút quay lại. Bật **Tự động ghi âm cuộc gọi 1–1**.
   Thực hiện cuộc gọi thử, kiểm logo đỏ/REC và file nghe lại được sau khi kết thúc.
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

Output: `build/libs/tp75-patches-0.8.0.mpp`, checksum và `build/build-info.json`.
Script chạy kiểm tra native pattern/rejection, nạp bundle bằng Morphe trên JVM,
kiểm đúng 13 patch hiển thị/dependency và hai phần DEX. Có fixture clone cho
validation, class component, provider/permission/account identity và guard gói gốc. Kiểm URI/domain, bypass thủ công
qua thread/lỗi; fixture chạy nhánh seen/delivery/callback và ảnh gốc bật/tắt. Có kiểm tra policy giữ
bài thường/đối tượng lạ, gate thông báo chỉ Story/Video và bảo toàn branch/channel
khi tắt công tắc. Có kiểm tra JVM cho bảng màu icon trên nền sáng/tối,
trạng thái tắt/chờ kết nối/kết thúc/callback trễ và WAV PCM16 hợp lệ/bị lỗi. Nó không thay thế
kiểm thử trên Android. Dependency công cụ không được đóng vào `.mpp`.

## Nguồn gốc và kiểm tra an toàn

- [Hook menu](patches/src/main/kotlin/tp75/patches/zalo/Tp75SettingsPatch.kt)
- [Extension giao diện](extensions/extension/src/main/java/tp75/extension/zalo/Tp75Settings.java)
- [Tương thích signer native](patches/src/main/kotlin/tp75/patches/zalo/NativeSignaturePatch.kt)
- [Build script](scripts/build.py) · [Kiểm tra](tests/Checks.kt)
- [Rà soát bảo mật](docs/security-review.md) · [Đối chiếu rebuild](docs/rebuild-result.json)
- [GPLv3](LICENSE) · [NOTICE](NOTICE) · [Mã bên thứ ba](THIRD-PARTY-NOTICES.md)

Fingerprint/hook và thuật toán signer native lấy từ Nezumi v1.8.1; phiên bản này
tham khảo thêm lifecycle/logo từ Zensetting zen.19 và phần lưu AAC/WAV của Nezumi.
Không chép nguyên extension/bundle của bốn nguồn tham khảo. Patch ẩn thay một word
ARM64 4 byte để bỏ qua một kiểm tra signer; chỉ áp dụng khi nhận diện đúng mẫu.
Không thêm quyền, SDK mạng, logger hoặc tính năng Drive vào extension TP75.
Nút đánh dấu đã xem tham khảo metadata ACK/snapshot chat và gọi cơ chế native Zalo;
mở link dùng bộ mở trình duyệt của Zalo. Không lưu/log nội dung tin hoặc tự upload qua dịch vụ khác.
Ghi âm dùng recorder native của cuộc gọi Zalo, tệp tạm trong cache và MediaStore
để xuất file; lấy tên từ model cuộc gọi Zalo để đặt tên bản ghi, không tự truy vấn
Contacts Provider hoặc thêm quyền danh bạ. Không tự mở micro riêng. Kiểm tra này không bảo đảm luôn ghi đủ hai chiều.

Không khẳng định an toàn tuyệt đối: chưa quét antivirus, kiểm tra lưu lượng,
chạy Zalo đã vá trên Android hoặc audit mọi dependency của công cụ build. Chưa có tự động phát hành/cập nhật.
