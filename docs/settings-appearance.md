# Giao diện Cài đặt TP75 0.5.0

Mẫu chính: ảnh màn **Tin nhắn** Zalo nền tối người dùng gửi trong phiên làm việc
29/11/2026. Tài liệu [Zalo Help về giao diện tối](https://help.zalo.me/huong-dan/chuyen-muc/quan-ly-tai-khoan-zalo/cac-setting/bat-giao-dien-toi-dark-mode-cua-zalo/)
xác nhận Zalo có chế độ sáng/tối; không cung cấp kích thước, mã màu hay đặc tả control.
Các thông số dưới đây là lựa chọn triển khai dựa trên ảnh và API trong nguồn tham khảo,
không phải thông số chính thức của Zalo.

| Thành phần | Triển khai |
| --- | --- |
| Thanh tiêu đề | 48dp, nút quay lại, tên trang 18sp đậm; lấy màu header của host |
| Nhóm chức năng | Nhãn 14sp đậm, xanh nhạt ở nền tối/xanh ở nền sáng; lề 16dp |
| Khoảng ngăn nhóm | 8dp, đen trên nền tối/xám nhạt trên nền sáng; không thêm khoảng trước nhóm đầu |
| Tùy chọn bật/tắt | Widget dòng và switch native Zalo, ẩn icon trái và dấu chevron, cao tối thiểu 54dp |
| Nội dung dài | Cho phép nhãn native xuống dòng; mô tả phụ 14sp, cùng lề 16dp |
| Vạch ngăn | Mảnh 1 pixel, lấy màu divider của host, bắt đầu từ lề 16dp |
| API native không có | Android Switch dự phòng, nhãn 16sp, thumb trắng, track xanh/xám |

Dòng **Cài đặt TP75** ở màn Cài đặt chính vẫn có bánh răng native và mũi tên phải.
Trang bên trong dùng bố cục không icon như màn Tin nhắn. Bản 0.5.0 thêm nhóm
Ảnh và liên kết, công tắc đã xem/hiển thị nút trong nhóm Riêng tư. Các tùy chọn và hành vi
lưu tức thời không thay đổi; xem [hướng dẫn tính năng](ads-and-settings.md) và
[tiện ích Nezumi](nezumi-features.md).

## Nghiệm thu trên thiết bị (chưa thực hiện)

1. Patch APK/APKM gốc đúng Zalo 26.11.01 ARM64, cài bản thử và mở Cài đặt TP75.
2. So với màn Tin nhắn trên cùng thiết bị/theme: lề trái, header, tiêu đề nhóm,
   màu switch bật/tắt, độ cao dòng, vạch ngăn và khoảng cách nhóm phải hài hòa.
3. Bật/tắt từng mục, quay lại/mở lại, xác nhận trạng thái giữ nguyên và đúng chức năng.
4. Thử sáng/tối, Việt/Anh, cỡ chữ 1.3 và màn ngang: nhãn không bị cắt, switch vẫn
   bấm được, cuộn hết trang, nút Back/system Back đưa về đúng màn trước.
5. Nếu lệch bố cục, ghi phiên bản/theme và ảnh thực tế để đối chiếu. Không dùng
   hình dựng hoặc mockup làm bằng chứng giao diện đã chạy đúng.

Môi trường hiện tại không có APK Zalo, emulator hoặc thiết bị adb kết nối. Đã
compile Java/Kotlin, chạy các kiểm tra JVM hiện có và kiểm đóng gói; chưa chụp
được trang thực tế hoặc xác minh giao diện giống hoàn toàn trên máy người dùng.
