# Tiện ích Nezumi trong TP75 0.5.0

Ba tính năng ban đầu tham khảo mã nguồn Nezumi v1.8.1 đã ghim trong thông báo bản quyền.
Chỉ hỗ trợ Zalo 26.11.01 ARM64 / 261101901 / Android 10+. Chưa kiểm thử APK thật.

| Bản vá/công tắc | Nhóm cài đặt | Tác dụng | Ban đầu |
| --- | --- | --- | --- |
| Ẩn hộp Doanh nghiệp | Giao diện Tin nhắn | Bỏ hộp Doanh nghiệp khỏi danh sách Tin nhắn | Tắt |
| Ẩn hộp Media | Giao diện Tin nhắn | Bỏ hộp Media khỏi danh sách Tin nhắn | Tắt |
| Ẩn trạng thái đang soạn tin | Riêng tư khi nhắn tin | Chặn tín hiệu bắt đầu soạn tin gửi đi, chat cá nhân và nhóm | Tắt |

Ẩn hộp chỉ tác động bước dựng danh sách; không xóa tin nhắn hoặc media. Tính năng
typing không chặn trạng thái đã xem, không đổi tín hiệu của người khác và giữ
đường gửi tín hiệu kết thúc soạn tin. Không nhập nguyên bộ tính năng Nezumi.

Bản 0.5.0 còn có [ảnh gốc, link ngoài và ẩn đã xem](photos-links-and-privacy.md).

## Cài và kiểm tra

1. Tải lại nguồn TP75 trong Morphe, chọn các bản vá cần dùng cùng **Cài đặt TP75**.
   Dùng APK/APKM gốc đúng phiên bản; không ghép với patch trùng chức năng của nguồn khác.
2. Patch/cài bản thử, vào Cá nhân → Cài đặt → **Cài đặt TP75**. Chỉ hiện công tắc
   tương ứng với bản vá đã chọn. Không chọn tiện ích thì không có nhóm đó.
3. Bật riêng một mục. Với hai hộp, tải lại Tin nhắn hoặc đóng/mở lại Zalo để danh
   sách được dựng lại. Quay lại không cần bấm Lưu.
4. Kiểm hai hộp bằng bật/tắt rồi tải lại: chỉ hộp mục tiêu đổi hiển thị; chat
   cá nhân/nhóm và nội dung cũ vẫn truy cập được. Tắt không khôi phục ngay danh sách cache.
5. Dùng tài khoản thử thứ hai quan sát chat cá nhân và nhóm: khi bật ẩn soạn tin,
   phía kia không thấy tín hiệu bắt đầu soạn của mình; tin nhắn vẫn gửi/nhận được.
   Tắt rồi thử lại để xác nhận tín hiệu trở lại. Đợi tín hiệu cũ hết hạn trước khi so sánh.
6. Mở lại Zalo, kiểm lựa chọn còn giữ; thử sáng/tối, Việt/Anh và chữ lớn. Xóa dữ
   liệu hoặc gỡ app có thể mất lựa chọn. Cập nhật giữ dữ liệu sẽ giữ các khóa cài đặt cũ.

Nếu sai mục hoặc chat có lỗi, tắt riêng công tắc và mở lại Zalo, giữ log/versionCode
để đối chiếu. Nếu fingerprint hoặc cấu trúc native không khớp, dừng patch thay vì ép áp dụng.

## Đã kiểm tra và còn thiếu

Build Java/Kotlin và nạp bundle bằng Morphe JVM; fixture kiểm gate typing giữ nhánh
gốc khi tắt hoặc khi trạng thái khác bắt đầu, từ chối frame thiếu thanh ghi. Các
kiểm tra hiện có cho quảng cáo, ghi âm, native và bảng màu vẫn chạy cùng build.

Chưa chạy bài nghiệm thu trên điện thoại, chưa xác minh fingerprint thực tế hoặc
khả năng phối hợp hai hook hộp trên cùng danh sách. Cần thử cả riêng từng patch và
chọn đồng thời hai patch; chỉ tắt công tắc không thay thế thử patch độc lập.
