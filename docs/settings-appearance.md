# Giao diện Cài đặt TP75 0.8.0

## Nguyên nhân các bản trước lệch layout

Đã tải và tách APK Zalo 26.11.01 / 261101901 ARM64 từ APKPure, xác minh chữ ký
`CN=zingtalk` có SHA-256 `d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df`.
Gói phân tích là biến thể Android 7+ (SDK 24); target TP75 hiện vẫn Android 10+.
Thông tin nguồn, checksum và tài nguyên đã đọc nằm trong
[native-settings-audit.json](native-settings-audit.json). APK/DEX/XML gốc giữ ngoài
Git, không đóng gói chúng vào bản vá.

Có hai nguyên nhân xác định từ mã native:

- TP75 mở một Dialog toàn màn hình, tự dựng header, scroll, insets, nhóm, dòng,
  mô tả và separator. Cùng màu/font vẫn không dùng quy tắc layout của Zalo.
- Các thử nghiệm dựng `ListItemSetting` bằng constructor bỏ qua `onFinishInflate()`.
  Chính bước inflate XML này mới khởi tạo `llRight`, margin divider, số dòng
  title/subtitle và vùng gắn switch native.

Các bản 0.6.x chỉnh cỡ chữ/vạch chỉ giải quyết từng biểu hiện. 0.8.0 thay phần
khung/trình dựng nội dung bằng cơ chế trang cài đặt native để xử lý nguyên nhân.

## Trang hiện tại

| Thành phần | Nguồn native được dùng |
| --- | --- |
| Màn hình | `Tp75SettingsView` được vá thành subclass `BaseSettingView` |
| Điều hướng | Navigator `V4().R0(...)` của màn cài đặt gốc, cùng stack Zalo |
| Header, Back, scroll và system bar/insets | `BaseSettingView` và `base_setting_view` của host |
| Dòng tùy chọn | Inflate `setting_message_v2_view`, lấy `itemSuggestSticker` đã chạy `onFinishInflate()` |
| Chữ chính/phụ, chiều cao, lề, nền và ripple | `ListItemSetting`/`ListItem` gốc; không ép font/padding/chiều cao |
| Switch và bấm cả dòng | `setSwitch`/`setCheckedChangeListener` của dòng đã inflate; không dựng switch dự phòng |
| Tiêu đề nhóm | Lấy trực tiếp header `t_small_m`, màu `section_label` từ XML Tin nhắn |
| Khoảng ngăn nhóm | Lấy View separator từ chính XML; không đoán màu hoặc số dp |
| Giải thích | Subtitle native của đúng dòng, rút gọn nội dung; hướng dẫn đầy đủ ở docs từng tính năng |
| Separator cuối nhóm | Dùng `getDivider()` của dòng cuối và ẩn đúng như nhóm native |

Dòng **Cài đặt TP75** ngoài màn cài đặt chính cũng được inflate từ
`setting_v2_view`. Native divider dưới **Quyền riêng tư** được bật lại sau khi host
hoàn tất setup, còn divider dưới TP75 ẩn vì TP75 kết thúc nhóm. Không vẽ thêm
foreground/Canvas. Giữ bánh răng native và mũi tên phải; nhãn tiếng Việt/Anh.

Không còn Dialog, ImageButton header, TextView tự đặt typography, switch vẽ tay
hoặc inset listener của TP75. Nếu API/template không khớp, báo nội dung/điều hướng
không khả dụng thay vì tự mở lại trang gần giống.

## Phạm vi và nghiệm thu

Giữ 13 bản vá, các khóa/mặc định preference, ghi âm/REC/tên bản ghi và các chức
năng khác. Chỉ hiện công tắc của patch được chọn; clone vẫn là tùy chọn trong
Morphe, không thêm switch clone trong trang.

1. Tải lại nguồn và vá APK/APKM gốc đúng versionCode/ABI. Cài bằng cùng package và
   khóa ký nếu cập nhật; kiểm cuối trang có **TP75 · 0.8.0**.
2. Mở Cài đặt TP75 từ dòng gốc: phải mở trong stack Zalo, header/Back/scroll/system
   bar cùng cách vận hành các trang native; kiểm cả Back nút/gesture.
3. So với trang Tin nhắn trên cùng thiết bị/theme/font scale: lề, header, nhóm,
   dòng có/không subtitle, switch bật/tắt và divider phải đồng bộ.
4. Bấm chữ và switch mỗi lần đổi một lần; mở lại để kiểm lựa chọn giữ nguyên.
   Thử riêng từng patch, tất cả patch và chỉ menu để kiểm danh sách đúng.
5. Thử sáng/tối, Việt/Anh, font scale 1.3, màn ngang, TalkBack và mở/đóng nhiều
   lần; không cắt nội dung hoặc tạo trùng mục/vạch/nút.
6. Nếu có lỗi, giữ versionCode, log và ảnh thực tế; không ép áp dụng khi guard
   patch báo ABI không khớp.

Đã đọc chữ ký, DEX và XML của APK tải về; có fixture vá superclass/constructor,
mảng options và chuỗi gọi lifecycle native, từ chối placeholder sai ABI. Đã áp dụng và dựng lại APK cho menu riêng, 12 patch mặc định và cả 13 patch có Clone;
kiểm bằng aapt thấy package clone/tài nguyên layout đổi đúng tên. DEX đầu ra
có superclass/mảng Q6/lifecycle H5 đúng và lớp BaseSettingView gốc không bị sửa.
Kết quả chi tiết trong [verification-0.8.0.json](verification-0.8.0.json).

**Chưa có thiết bị/emulator đăng nhập Zalo để chụp và đối chiếu render.** Dùng đúng
native class/template giảm sai lệch từ UI tự vẽ, nhưng không coi phân tích APK
hoặc build thành công là chứng minh giao diện đã khớp 100% trên máy người dùng.
