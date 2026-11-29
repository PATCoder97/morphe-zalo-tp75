# Nghiên cứu Zalo PC Windows — 29/11/2026

Đã tải bộ cài chính thức, xác minh chữ ký và phân tích tĩnh bản **x64 26.11.20**.
Có vị trí ứng viên cho menu TP75 và xử lý tin nhắn, nhưng **chưa có bản vá PC chạy
được**. Không thể chuyển `.mpp` Android sang PC hoặc chỉ sửa JavaScript rồi đóng
ASAR lại: build này ràng buộc ASAR với executable đã ký.

## Nguồn và xác thực

Trang [Zalo PC chính thức](https://zalo.me/pc) dùng
[script chọn bản tải](https://zalo.me/pc/static/common/js/pc-download-detect.js)
theo hệ điều hành/kiến trúc. Tại thời điểm nghiên cứu:

| Yêu cầu tải | Kết quả chuyển hướng |
| --- | --- |
| Windows 10.0, x64 | `ZaloSetup-x64-26.11.20.exe` |
| Windows, không chỉ rõ OS/arch | `ZaloSetup-26.11.12.exe` |

Bản mục tiêu x64 có executable ứng dụng PE x86-64, FileVersion
`26.11.20.3672`. Installer **252.167.224 byte**, SHA-256
`182e2e755ce01dc88d85dd6e563864ecb0336c604a0eb195ee66656da6638600`.
Cả installer và executable ứng dụng đều được Windows
`Get-AuthenticodeSignature` xác nhận **Valid**, signer **VNG GROUP JSC**,
thumbprint `6C794B914539D093D0E656BAB75F6723A3DD0CCA`.
Installer còn được kiểm bằng osslsigncode, signature/CRL đều đạt.
[Download audit](download-audit.json) lưu URL, checksum và kết quả.

Chữ ký hợp lệ chứng minh nguồn ký/tính toàn vẹn trong phạm vi kiểm tra, không
chứng minh toàn bộ ứng dụng không có mã độc. Bản mặc định 26.11.12 chỉ được tải
và đọc metadata installer; chưa đánh giá kiến trúc/bảo vệ của ứng dụng bên trong,
không đề xuất dùng bản này để né ràng buộc của nhánh mới.

## Cấu trúc đã xác định

```text
ZaloSetup-x64-26.11.20.exe           NSIS
└── $PLUGINSDIR/app-64.7z
    ├── Zalo.exe                    launcher ngoài thư mục version
    └── Zalo-26.11.20/
        ├── Zalo.exe                Electron/43.8.7, đã ký VNG
        ├── resources/app.asar      bootstrap, main/preload, giao diện JS/CSS
        ├── resources/app.asar.unpacked/   native modules
        ├── ZaloAttest.exe
        └── plugins/capture/ZaloCall.exe   tiến trình gọi native, nhập Qt5
```

ASAR chứa **13.147 file**, gồm 43 file unpacked. Công cụ chỉ đọc đã kiểm hash
SHA-256 toàn file và block theo metadata của cả **13.147 file**, không phát hiện
sai lệch. Đây là kiểm tra nhất quán với header đã tải, không phải quét virus.
Bootstrap đi qua debug policy rồi chọn main hoặc compact-app; hai nhánh cần
được tính đến khi thiết kế patch. Không thực thi các file JS/EXE để phân tích.

Giao diện dùng React/Webpack và CSS có biến theme của Zalo. Đã tìm được nơi
lắp danh sách tab cài đặt, menu/content/stack nội bộ, cùng các tab Chung, Bảo mật,
Quyền riêng tư, Giao diện, Tin nhắn, Cuộc gọi. Hướng tích hợp TP75 là thêm mục vào
chính danh sách này, dùng component và theme PC gốc. Không mang layout Android
sang PC; cũng không lấy các component mang tên `debugger-settings` làm mẫu cho
cài đặt thông thường.

## Ràng buộc quan trọng trước khi làm patch

1. **ASAR integrity bật thật trong executable.** Đọc fuse wire thấy
   `EnableEmbeddedAsarIntegrityValidation=true`, `OnlyLoadAppFromAsar=true`;
   `RunAsNode`, `EnableNodeOptionsEnvironmentVariable` và
   `EnableNodeCliInspectArguments` đều tắt. SHA-256 của JSON header ASAR xuất hiện
   trong executable: `da8db36bbdc9a12cb94ca02f14a353c2abfbb9835184195a7c0c74b5c2fcdcf1`.
   Không chỉ suy đoán từ việc ASAR có trường integrity.
2. **Hệ quả:** theo cơ chế Electron, sửa file hoặc đóng ASAR mới làm mất chuỗi
   hash khớp với executable. Cập nhật cả hash/thiết lập trong executable sẽ ảnh
   hưởng chữ ký VNG của phần đã sửa; không thể tự ký lại thành nhà phát hành VNG.
   Vì vậy chưa chọn hướng chỉ thay ASAR hoặc mở remote debugging làm cơ chế vá.
3. **Có debug guard và attestation.** Bootstrap kiểm chính sách debug trước khi
   khởi động; có `ZaloAttest.exe`, native module `z-attest` và IPC liên quan.
   Chưa xác định đầy đủ phạm vi attestation, ảnh hưởng tới đăng nhập hoặc server.
   Không kết luận chỉnh UI chắc chắn bị khóa tài khoản, cũng không đảm bảo sẽ
   được chấp nhận. Chưa gỡ/tắt các cơ chế này.
4. **Gọi điện là phần native riêng.** Main process khởi chạy
   `plugins/capture/ZaloCall.exe`; import table có Qt5 Core/Gui/Widgets/Multimedia.
   Đổi CSS trang chính không đủ để thêm REC vào cửa sổ gọi hoặc lấy đủ hai chiều
   âm thanh. Cần phân tích IPC/vòng đời/audio của tiến trình này riêng.
5. **Có cập nhật binary và resource.** Đã thấy luồng `chkUpdate`, tải resource,
   đối chiếu SHA-256 và chạy updater với `update_meta.json`/app root. Cập nhật có
   thể thay phần đã vá. `app-update.yml` chứa localhost không đủ để kết luận
   server cập nhật bị chuyển lạ: code có đường dùng HTTP server cục bộ cho updater.
   Chưa chạy luồng cập nhật và không tắt auto-update của người dùng.

Cơ sở đối chiếu: [ASAR integrity](https://www.electronjs.org/docs/latest/tutorial/asar-integrity),
[Electron fuses](https://www.electronjs.org/docs/latest/tutorial/fuses),
[mapping fuse chính thức](https://github.com/electron/fuses/blob/main/src/config.ts),
[ý nghĩa chữ ký Authenticode](https://learn.microsoft.com/en-us/windows-hardware/drivers/install/authenticode).
Chi tiết số liệu/mốc byte nằm trong [static-analysis.json](static-analysis.json).

## Khả năng chuyển các chức năng TP75

Các mục dưới đây là đánh giá từ mã tĩnh, **chưa phải tính năng đã triển khai**.

| Chức năng | Bằng chứng/khó khăn | Ưu tiên nghiên cứu tiếp |
| --- | --- | --- |
| Menu và trang TP75 cùng theme PC | Đã tìm danh sách tab, component cài đặt và biến CSS theme | Đầu tiên, sau khi giải quyết cách nạp phần sửa |
| Mở link bằng trình duyệt ngoài | Có hàm mở link/`openExternal`; phải xác định hành vi hiện tại và lọc loại URL | Sớm; tránh thêm công tắc trùng tính năng PC đã có |
| Ẩn đã xem | Có `sendSeen`/`sendGroupSeen`, hàng đợi retry và các luồng delivery riêng | Cần kiểm tất cả đường gửi, bảo toàn delivery/callback và nút đánh dấu thủ công |
| Ẩn đang soạn | Có marker typing, chưa chốt điểm gửi outbound | Sau menu; không lấy marker hiển thị typing làm bằng chứng đã chặn gửi |
| Ảnh chất lượng gốc | Chưa xác minh đầy đủ picker và pipeline gửi ảnh PC | Kiểm tùy chọn gốc sẵn có trước khi thêm patch |
| Ẩn quảng cáo/đề xuất/hộp nội dung | Chưa xác nhận PC có cùng thành phần như Android | Chỉ làm sau khi thấy đúng nội dung trong UI PC |
| Tự động ghi âm, tên liên hệ, REC | Cuộc gọi ở tiến trình Qt riêng, chưa chứng minh điểm lấy PCM/luồng gọi | Đợt nghiên cứu riêng; không hứa sao chép hook Android |
| Clone/chạy nhiều tài khoản | Có single-instance lock; còn profile, IPC và tiến trình native | Không chỉ đổi tên EXE; cần chứng minh tách dữ liệu/instance trước |

## Hướng triển khai đề xuất

- Chốt một version/hash x64 làm mục tiêu. Chưa tạo bộ vá dùng chung mọi bản và
  chưa đưa tính năng PC vào nguồn Morphe Android.
- Bài chứng minh đầu tiên chỉ là **thêm menu TP75, mở/đóng đúng trang và lưu một
  công tắc thử** trên bản sao offline, profile thử riêng. Trước đó phải chốt cách
  nạp phần sửa, hệ quả chữ ký/integrity và kiểm hành vi attestation. Chưa có kết
  quả cho bước này, chưa chọn cách sửa executable để phát hành.
- Nếu tiếp tục thành công, công cụ vá phải kiểm version/hash, giữ bản sao đúng
  checksum, kiểm đầu ra, có khôi phục và từ chối bản lạ. Không tự áp lại vào bản
  Zalo vừa cập nhật. Đây là yêu cầu thiết kế tương lai, chưa có patcher.
- Sau UI mới thử từng tiện ích, rồi ghi âm/REC trong đợt riêng. Test Windows với
  tài khoản thử, cả cửa sổ chính/compact, theme, back stack, gửi/nhận, direct/group,
  delivery/retry, gọi hai chiều và cập nhật/khôi phục.

Kết luận kỹ thuật hiện tại: **có mã/tài nguyên để nghiên cứu tiếp, nhưng chưa chứng
minh được một cách vá PC vừa hoạt động vừa giữ nguyên chuỗi xác thực VNG**.
Không khẳng định “Electron nên chỉ sửa vài file JS là xong”.

## Tái lập kiểm tra chỉ đọc

Giữ installer/bản giải nén trong `downloads/windows-pc/` ở thư mục cha dự án,
ngoài Git. Dùng 7-Zip giải NSIS, rồi giải `$PLUGINSDIR/app-64.7z` vào thư mục mới;
không chạy installer và không dùng thư mục profile Zalo đang làm việc.
Với Python **3.11+**, từ root repo:

```bash
python3 research/windows/inspect.py ../downloads/windows-pc/app-x64/Zalo-26.11.20 --output /tmp/zalo-pc-analysis.json
python3 research/windows/test_inspect.py
```

Công cụ chỉ đọc file, không import JavaScript của host, không gọi EXE, không sửa
ASAR/fuse/executable, không đọc tài khoản/profile và không truy cập mạng. Nó
kiểm header/bounds/tên đường dẫn, file/block hash, fuse wire và marker vị trí;
JSON đầu ra không chứa mã nguồn hoặc nội dung chat. Chữ ký nhà phát hành phải
kiểm riêng bằng Windows `Get-AuthenticodeSignature` hoặc osslsigncode.

Đã kiểm 5 fixture: đọc/hash/fuse không thay dữ liệu; hash sai; offset/tên nguy hiểm;
header cụt; đường dẫn unpacked qua symlink ra ngoài. Chạy scanner trên bản thật
đạt 13.147/13.147 hash; `git diff --check` đạt. Không thay Android bundle, không
cần build lại `.mpp` và không phát hành APK/installer/JS/CSS của Zalo.

**Giới hạn:** chưa cài/chạy Zalo PC, chưa đăng nhập, chưa có ảnh UI hoặc bản vá
thực thi, chưa thử gọi/thu âm/cập nhật/khôi phục. PowerShell Windows chỉ dùng để
xác minh chữ ký file đã tải. Đây là hồ sơ nghiên cứu, không phải bản PC phát hành.
