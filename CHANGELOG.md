# Changelog

## 0.8.0 — 2026-11-29

- Tách APK Zalo 26.11.01 có chữ ký đã xác minh để đối chiếu BaseSettingView, layout Tin nhắn và lifecycle ListItemSetting.
- Bỏ Dialog/header/scroll/insets/dòng/switch tự dựng; mở subclass BaseSettingView qua navigator native Zalo.
- Inflate header nhóm, separator và ListItemSetting từ setting_message_v2_view; chạy đủ onFinishInflate, dùng subtitle/switch/divider native.
- Dòng TP75 ngoài cũng inflate native; bật divider Quyền riêng tư sau setup host, ẩn divider TP75 cuối nhóm.
- Thêm kiểm native subclass trên DEX extension thật; sửa truyền host qua register range khi hàm gốc nhiều thanh ghi.
- Giữ 13 bản vá và preference. Chưa có ảnh render Android để chứng minh khớp 100%.

## 0.7.0 — 2026-11-29

- File ghi âm mới lấy tên hiển thị từ model cuộc gọi Zalo (b(Context), d() dự phòng), giữ chiều gọi và thời gian.
- Chụp tên khi bắt đầu mỗi đoạn và truyền bản sao sang saver khi dừng, tránh đọc tên cuộc gọi sau. Thiếu tên giữ call_in/out.
- Chuẩn hóa Unicode/ký tự tên file, giới hạn 40 code point; kiểm tên tiếng Việt, ký tự lỗi, tên trống và emoji dài.
- Không đổi tên file cũ, không tự truy vấn Contacts Provider hoặc thêm quyền danh bạ. Chưa kiểm Android/native name resolver.

## 0.6.3 — 2026-11-29

- Bỏ vạch dưới mục TP75 theo yêu cầu; chỉ vẽ vạch trên, ngăn Quyền riêng tư với TP75. Khoảng ngăn nhóm có sẵn bên dưới được giữ.
- Không đổi font hoặc hook tính năng của 0.6.2.

## 0.6.2 — 2026-11-29

- Sửa lỗi separator 0.6.1 chỉ có phía dưới TP75: thêm vạch phía trên, ngăn Quyền riêng tư với TP75, canh mép chữ.
- Sửa tiêu đề TP75 còn bị phóng 18/16 và ép bold: lấy trực tiếp typography của tiêu đề Cài đặt/Settings native đang hiển thị. Nếu không tìm được thì dùng cỡ/kiểu chữ dòng native, không phóng lớn.
- Chữ dòng giữ cách lấy từ list_title Zalo; không giảm tùy tiện các công tắc hay mô tả.
- Đối chiếu hai ảnh người dùng chỉ ra lỗi; chưa có ảnh Android chạy bản 0.6.2 để xác minh kết quả.

## 0.6.1 — 2026-11-29

- Cỡ chữ dòng Cài đặt TP75 lấy từ TextView list_title của dòng cài đặt Zalo gốc, thay vì luôn đặt 16sp.
- Sao chép typeface/letter spacing/font padding/line spacing; dùng kích thước pixel đã được host áp font scale để tránh nhân scale lại.
- Mô tả/nhóm theo tỷ lệ 14/16, header 18/16 của chữ dòng. Nếu không đọc được mẫu native thì giữ fallback 16/14/18sp.
- Thêm separator dưới dòng TP75 ngoài màn cài đặt chính, màu theo theme và canh mép chữ native, không bọc lại dòng trong layout mới.
- Giữ switch, hook và preference. Đã compile và kiểm bundle; chưa đo/chụp so sánh UI trên Android.

## 0.6.0 — 2026-11-29

- Thêm Nhân bản ứng dụng từ Nezumi v1.8.1, mặc định không chọn; tùy chọn tên gói và tên app tiếng Việt trong Morphe.
- Tách provider/custom permission/account type và định danh self-process; giữ namespace class gốc.
- Thay API setSwitch của dòng cài đặt và Switch Android bằng component Switch riêng của Zalo.
- Fallback vẽ dáng 40×24dp theo mẫu, dùng màu switch theme; vùng bấm 48dp và hỗ trợ RTL/disabled/reduced motion.
- Thêm fixture clone resource/validation/dependency/options; chưa chạy Android hoặc cài thử clone.

## 0.5.0 — 2026-11-29

- Thêm Gửi ảnh chất lượng gốc, Mở liên kết bằng trình duyệt ngoài và Ẩn trạng thái đã xem từ Nezumi v1.8.1; giữ Ẩn trạng thái đang soạn tin đã có.
- Công tắc mới mặc định tắt. Ảnh gốc giữ bộ chọn native; link ngoài còn tuân lựa chọn mở link của Zalo.
- Có nút Đánh dấu đã xem để gửi chủ động, tùy chọn ẩn nút, bypass theo thread và giữ delivery ACK.
- Trang cài đặt giữ bố cục 0.4.1, bổ sung nhóm Ảnh và liên kết và mục riêng tư.
- Thêm kiểm URI/domain, bypass/thread/lỗi và ma trận nhánh seen/callback/photo/external; chưa kiểm APK/Android.

## 0.4.1 — 2026-11-29

- Chỉnh trang Cài đặt TP75 theo ảnh màn Tin nhắn Zalo do người dùng cung cấp: bỏ icon các tùy chọn, nhãn nhóm xanh, lề 16dp, vạch ngăn mảnh và khoảng ngăn nhóm 8dp.
- Giữ công tắc native Zalo bên phải, điều chỉnh thanh tiêu đề 48dp và hỗ trợ nhãn dài xuống dòng. Fallback switch dùng màu xanh/xám.
- Giữ dòng bánh răng TP75 ở màn cài đặt chính; không đổi hook, khóa preference hoặc mặc định tính năng.
- Đã build/kiểm JVM và bundle; chưa có thiết bị để chụp/xác minh UI thực tế.

## 0.4.0 — 2026-11-29

- Việt hóa tên và mô tả chín bản vá trong Morphe; trang Cài đặt TP75 theo ngôn ngữ Zalo.
- Thêm ẩn hộp Doanh nghiệp, ẩn hộp Media và ẩn trạng thái đang soạn tin từ Nezumi v1.8.1.
- Ba công tắc mới mặc định tắt, chỉ hiện nếu chọn patch tương ứng; thêm nhóm Giao diện Tin nhắn/Riêng tư.
- Thêm fixture kiểm tra nhánh typing khi tắt hoặc gửi trạng thái kết thúc; chưa kiểm thử APK/Android.

## 0.3.0 — 2026-11-29

- Thêm bốn patch quảng cáo với công tắc runtime riêng: Tin nhắn, Nhật ký, đề xuất Video, thông báo Story/Video.
- Trang TP75 chia nhóm kiểu Nezumi, dùng dòng/công tắc/font và tài nguyên theme Zalo khi có.
- Chỉ hiện công tắc của patch đã chọn; mặc định quảng cáo bật, ghi âm tắt.
- Kiểm tra policy/guard và chèn gate thông báo bằng fixture; chưa kiểm thử APK/Android thực tế.

## 0.2.2 — 2026-11-29

- Chuyển REC xuống dưới thời gian cuộc gọi thoại/video theo bố cục Nezumi.
- Không đặt REC ở vùng HD/logo; nếu thiếu timer tương thích thì ẩn dòng REC.
- Khôi phục các dòng phía dưới khi dừng/đổi bố cục, giữ hiệu ứng đỏ trên logo.
- Đã build/kiểm bundle; chưa xác minh trên điện thoại.

## 0.2.1 — 2026-11-29

- Sửa icon đen: lấy màu từ vùng icon native sau bố cục, fallback xanh thay vì đen.
- Thay popup bằng trang TP75 toàn màn hình kiểu Nezumi, có tiêu đề và nút quay lại.
- Công tắc dùng control native của Zalo khi tương thích, giữ nguyên trạng thái ghi âm.
- Test palette sáng/tối và test hiện có; chưa xác minh giao diện Android.

## 0.2.0 — 2026-11-29

- Khớp màu icon theo tint/filter hoặc màu vector của dòng Zalo thực tế.
- Thêm Automatic call recording, công tắc nhớ trạng thái (mặc định tắt).
- Logo Zalo nhấp đỏ và REC mm:ss trong khi ghi; tự dừng/lưu khi kết thúc.
- Xuất Music/TP75Recordings dưới dạng M4A hoặc WAV dự phòng, không kèm logger.
- Thêm test state guard và WAV parser; chưa kiểm thử Android.

## 0.1.1 — 2026-11-29

- Dùng widget cài đặt native của Zalo cho dòng TP75.
- Thêm icon cài đặt Zalo và mũi tên phải native; dùng màu theme Zalo.
- Giữ kiểm tra trùng dòng và không làm lỗi host nếu API widget thay đổi.
- Đã compile/kiểm bundle trên JVM; chưa xác minh UI Android.

## Sửa metadata nguồn — 2026-11-29

- Bỏ đuôi `Z` ở `created_at` để Morphe đọc được bằng `LocalDateTime.parse`.
- Cung cấp nhánh `dev` cho tùy chọn Bản vá phát hành trước.
- Giữ nguyên mã patch và checksum bản `.mpp` 0.1.0 đã phát hành.

## 0.1.0 — 2026-11-29

- Thêm mục TP75 Settings trong Cài đặt Zalo và hộp thông tin riêng.
- Kèm dependency ẩn cho tương thích signer ARM64, dựa trên Nezumi v1.8.1.
- Chỉ target Zalo 26.11.01 ARM64 / versionCode 261101901 / Android 10+.
- Đã build và kiểm tra nạp bundle trên JVM; chưa kiểm thử trên Android.
