# Giao diện Cài đặt TP75 0.6.3

Mẫu chính: ảnh màn **Tin nhắn** Zalo nền tối người dùng gửi trong phiên làm việc
29/11/2026. Tài liệu [Zalo Help về giao diện tối](https://help.zalo.me/huong-dan/chuyen-muc/quan-ly-tai-khoan-zalo/cac-setting/bat-giao-dien-toi-dark-mode-cua-zalo/)
xác nhận Zalo có chế độ sáng/tối; không cung cấp kích thước, mã màu hay đặc tả control.
Các thông số dưới đây là lựa chọn triển khai dựa trên ảnh và API trong nguồn tham khảo,
không phải thông số chính thức của Zalo.

| Thành phần | Triển khai |
| --- | --- |
| Thanh tiêu đề | 48dp, nút quay lại, tên trang lấy cỡ/kiểu chữ từ tiêu đề Cài đặt/Settings native; không ép đậm/phóng lớn (fallback theo chữ dòng, 16sp nếu thiếu mẫu); lấy màu header của host |
| Nhóm chức năng | Nhãn đậm cỡ 14/16 lần chữ dòng native (fallback 14sp), xanh nhạt ở nền tối/xanh ở nền sáng; lề 16dp |
| Khoảng ngăn nhóm | 8dp, đen trên nền tối/xám nhạt trên nền sáng; không thêm khoảng trước nhóm đầu |
| Tùy chọn bật/tắt | Dòng chữ lấy kích thước/typeface của `list_title` Zalo, không icon, Switch tạo trực tiếp từ `com.zing.zalo.zdesign.component.Switch`, cao dòng tối thiểu 54dp |
| Nội dung dài | Nhãn dùng TextView sao chép typeface/kích thước từ host, cho phép xuống dòng; mô tả phụ cỡ 14/16 chữ dòng, cùng lề 16dp |
| Vạch ngăn | Mảnh 1 pixel, lấy màu divider của host, bắt đầu từ lề 16dp |
| API native không có | CompoundButton vẽ track 40×24dp, thumb 20dp/inset 2dp; màu `switch_on_track`/`switch_off_track`/`switch_handle` theo host, có fallback |

Dòng **Cài đặt TP75** ở màn Cài đặt chính vẫn có bánh răng native và mũi tên phải.
Bản 0.6.3 chỉ vẽ đường ngăn 1 pixel phía trên dòng, màu `divider_01` theo theme;
vạch nằm giữa Quyền riêng tư và TP75. Không thêm gạch phía dưới vì đã có khoảng ngăn nhóm;
điểm bắt đầu theo mép chữ native (hỗ trợ RTL), không kẻ qua vùng icon.
Vẽ trên foreground của chính dòng để giữ layout cha và foreground có sẵn.
Trang bên trong dùng bố cục không icon như màn Tin nhắn. Bản 0.5.0 thêm nhóm
Ảnh và liên kết, công tắc đã xem/hiển thị nút trong nhóm Riêng tư. Các tùy chọn và hành vi
lưu tức thời không thay đổi; xem [hướng dẫn tính năng](ads-and-settings.md) và
[tiện ích Nezumi](nezumi-features.md).

Bản 0.6.0 bỏ cả API `setSwitch` của dòng cài đặt lẫn Switch Android dự phòng.
Switch native giữ drawable/tint của host, không bị TP75 ép tint. Bấm cả dòng hoặc
nút đều đổi một lần; vùng bấm trailing tối thiểu 48dp. Fallback hỗ trợ RTL, trạng thái
disabled và tắt animation theo hệ thống; hủy animator khi view rời cửa sổ.

Bản 0.6.1 lấy mẫu chữ từ `list_title` của dòng Quyền riêng tư native dùng để mở
trang TP75. Sao chép kích thước pixel, typeface, letter spacing, text scale X,
font padding và line spacing; không nhân lại Android font scale. Các vai trò
nhóm/mô tả theo tỷ lệ cũ của chữ dòng. Từ 0.6.2, header lấy mẫu riêng bằng
cách tìm TextView Cài đặt/Settings hiển thị phía trên dòng Quyền riêng tư trong view
hiện tại; không giữ view hoặc context trong static field. Thiếu header thì dùng
chữ dòng; thiếu cả mẫu native thì fallback dòng/header 16sp, nhóm/mô tả 14sp. Mở lại trang TP75 sau khi đổi cỡ chữ trong Zalo/hệ thống.

## Đối chiếu ảnh người dùng

Ảnh gửi sau bản 0.6.1 cho thấy thiếu đường ngăn giữa Quyền riêng tư và TP75,
header TP75 lớn/đậm hơn header Cài đặt. Đây là bằng chứng lỗi của bản trước,
không phải ảnh xác minh bản 0.6.2. Mã mới loại bỏ hai nguyên nhân đã xác định;
vẫn cần ảnh chạy thực tế để khẳng định bố cục cuối cùng đã khớp.

## Nghiệm thu trên thiết bị (chưa thực hiện)

1. Patch APK/APKM gốc đúng Zalo 26.11.01 ARM64, cài bản thử và mở Cài đặt TP75.
2. So với màn Tin nhắn trên cùng thiết bị/theme: lề trái, header, tiêu đề nhóm,
   cỡ chữ/độ đậm so với dòng Quyền riêng tư native, màu switch bật/tắt, độ cao dòng, vạch ngăn và khoảng cách nhóm phải hài hòa.
3. Ở màn cài đặt chính, kiểm vạch giữa Quyền riêng tư/TP75 canh mép chữ và không có gạch thêm dưới TP75, đúng màu sáng/tối;
   ra/vào nhiều lần không tạo dòng/vạch trùng và bấm vẫn mở đúng trang.
   Kiểm bấm trực tiếp nút và bấm chữ/khoảng trống chỉ đảo trạng thái một lần;
   thử bàn phím/TalkBack đọc được nhãn và trạng thái. Bật/tắt từng mục, quay lại/mở lại, xác nhận trạng thái giữ nguyên và đúng chức năng.
4. Thử sáng/tối, Việt/Anh, cỡ chữ 1.3 và màn ngang: nhãn không bị cắt, switch vẫn
   bấm được, cuộn hết trang, nút Back/system Back đưa về đúng màn trước.
5. Nếu lệch bố cục, ghi phiên bản/theme và ảnh thực tế để đối chiếu. Không dùng
   hình dựng hoặc mockup làm bằng chứng giao diện đã chạy đúng.

Môi trường hiện tại không có APK Zalo, emulator hoặc thiết bị adb kết nối. Đã
compile Java/Kotlin, chạy các kiểm tra JVM hiện có và kiểm đóng gói; chưa chụp
được trang thực tế hoặc xác minh giao diện giống hoàn toàn trên máy người dùng.
