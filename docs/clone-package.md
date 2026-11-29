# Nhân bản ứng dụng — TP75 0.6.0

Tham khảo bản vá Clone package của Nezumi v1.8.1. Mục tiêu là tạo APK Zalo có
tên gói khác để cài cạnh bản gốc, không phải chuyển tài khoản hoặc sao chép dữ liệu
đang có. Chỉ khai báo Zalo gốc 26.11.01 ARM64 / 261101901 / Android 10+.

## Cấu hình trong Morphe

1. Tải lại nguồn TP75, chọn APK/APKM **gốc** đúng phiên bản.
2. Chọn **Nhân bản ứng dụng**. Bản vá mặc định **không chọn**, không có công tắc
   tương ứng trong Cài đặt TP75 của Zalo.
3. Mở tùy chọn bản vá, nhập:

   | Tùy chọn | Mặc định | Quy tắc |
   | --- | --- | --- |
   | Tên gói bản nhân bản (`packageName`) | `com.zing.zalo.tp75` | Khác `com.zing.zalo` và mọi clone đã cài; các phần bắt đầu bằng chữ, chỉ dùng chữ/số/gạch dưới, ngăn bằng dấu chấm; tối đa 255 ký tự |
   | Tên ứng dụng nhân bản (`appName`) | `Zalo TP75` | Tên launcher/cài đặt Android; không rỗng, không ký tự điều khiển, tối đa 80 ký tự |

4. Muốn thêm các tính năng TP75 thì chọn riêng những bản vá đó. Clone chỉ kéo
   theo phần tài nguyên và tương thích signer, không tự thêm menu TP75.
5. Vá/xuất/cài APK clone. Kiểm tên và tên gói trong phần Thông tin ứng dụng Android.
6. Dùng **tài khoản Zalo khác** trong mỗi bản. Kiểm đăng nhập, gửi/nhận tin, gọi và
   thông báo khi cả hai bản đang chạy.

Ví dụ clone thứ hai có thể dùng `com.zing.zalo.tp75.work` và tên `Zalo Công việc`.
Dùng lại một tên gói có thể cập nhật/thay thế clone đang có thay vì tạo bản mới;
khả năng cập nhật còn phụ thuộc chữ ký APK. Không trộn với bản vá đổi package khác.

## Phần được đổi

- Package manifest và nhãn ứng dụng/launcher.
- Định danh provider, URI gốc provider, custom permission và task affinity phù hợp.
- Account type trong `authenticator.xml`, `syncadapter.xml`, `contacts.xml`.
- Hằng định danh self-process/account owner và chuỗi identity đã nhận diện trong DEX.
- Tên lớp component tương đối được chuyển thành tên đầy đủ theo package **gốc**,
  vì các lớp DEX vẫn giữ namespace Zalo. Quyền hệ thống và query tới ứng dụng ngoài
  không bị đổi hàng loạt.

Không sao chép dữ liệu/phiên đăng nhập của bản gốc. Dữ liệu riêng và preference nằm
trong sandbox package mới theo Android; không coi đây là bằng chứng mọi đường dẫn
đã được cô lập. Các bản có ghi âm vẫn xuất chung thư mục công khai
`Music/TP75Recordings`. Hạn chế đăng nhập/phiên phía máy chủ vẫn áp dụng.

## Kiểm tra nghiệm thu (chưa thực hiện trên Android)

| Tình huống | Kết quả cần kiểm |
| --- | --- |
| Không chọn Clone | Package/tên app giữ nguyên; các bản vá TP75 khác dùng bình thường |
| Chọn Clone với mặc định | Cài cạnh bản gốc; có hai icon/tên gói riêng |
| Thêm clone với gói khác | Không xung đột provider/custom permission; có thêm app riêng |
| Nhập gói gốc/sai cú pháp hoặc tên trống | Morphe từ chối cấu hình hoặc patch dừng |
| Đưa APK đã đổi package vào vá Clone | Guard từ chối, không đổi package lần nữa |
| Đăng nhập tài khoản khác ở hai bản | Xác nhận cả hai phiên hoạt động theo giới hạn máy chủ |
| Gửi ảnh/tin, gọi, sync danh bạ, mở link, nhận thông báo | Không truy cập nhầm dữ liệu/app, ghi lại các lỗi nếu có |
| Chọn Clone cùng các tính năng TP75 | Menu/toggle tìm đúng tài nguyên của package mới, lựa chọn tách khỏi bản gốc |

Đã có fixture kiểm validation, class component, provider/permission/account
identity và guard gói đầu vào. Chưa patch APK thật, chưa kiểm resource rebuild,
cài song song, đăng nhập, push, deeplink, đồng bộ tài khoản hoặc native startup.
Nếu có xung đột/lỗi, giữ log và tên gói thử; không gỡ bản gốc để coi clone là đã chạy đúng.
