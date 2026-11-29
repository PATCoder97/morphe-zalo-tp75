# Ghi âm tự động TP75 0.7.0

## Bật và sử dụng

Điều kiện: Zalo gốc 26.11.01 ARM64, versionCode 261101901, Android 10+; đã áp dụng
**Tự động ghi âm cuộc gọi** trong Morphe. Patch này kéo theo Cài đặt TP75 và
phần tương thích signer. Nếu chỉ chọn Cài đặt TP75 thì không hiện công tắc.

1. Trong Morphe tải lại nguồn TP75 và patch **APK/APKM Zalo gốc**, không patch đè
   APK đã sửa bằng nguồn khác. Kiểm tra sao lưu trước bước cài đặt nếu cần gỡ app.
2. Vào Cá nhân → Cài đặt → Cài đặt TP75. Bật **Tự động ghi âm cuộc gọi 1–1**.
   Trang mở toàn màn hình; nút quay lại trên thanh tiêu đề hoặc Back của Android
   đưa về Cài đặt Zalo và giữ trạng thái vừa chọn. Mặc định công tắc tắt.
3. Thử gọi một tài khoản thử. Khi đang đổ chuông chưa bắt đầu ghi. Khi kết nối,
   recorder native được yêu cầu bắt đầu; logo Zalo trên màn gọi nhấp đỏ và có
   **REC mm:ss** ngay dưới thời gian cuộc gọi, canh giữa; không chèn ở vùng HD/logo.
   Bộ đếm dùng đồng hồ monotonic, không phụ thuộc chỉnh giờ máy.
   Nếu chưa có timer hiển thị hoặc bố cục không tương thích, REC ẩn; ghi âm vẫn
   theo công tắc/vòng đời cuộc gọi và logo vẫn có hiệu ứng đỏ.
4. Kết thúc cuộc gọi hoặc tắt công tắc: dừng, lưu đoạn đã thu, khôi phục logo và bỏ
   REC. Nếu bật lại trong cuộc gọi vẫn kết nối có thể tạo đoạn ghi mới. Các callback
   chậm của cuộc gọi cũ không được phép khởi động ghi cho cuộc gọi mới.
5. Mở ứng dụng quản lý tệp → `Music/TP75Recordings`, tìm
   `<Tên_hiển_thị>_in_yyyyMMdd_HHmmss_SSS.m4a` (gọi đến) hoặc
   `<Tên_hiển_thị>_out_yyyyMMdd_HHmmss_SSS.m4a` (gọi đi). Tên lấy từ model cuộc gọi
   Zalo tại lúc bắt đầu ghi, có thể khác danh bạ điện thoại. Nếu không có tên thì
   dùng `call_in_...`/`call_out_...`. Tên chứa thời gian bắt đầu tới mili giây.
   Mở file và nghe để tự kiểm đủ tiếng hai bên. REC chỉ báo lệnh native đã khởi
   động thành công, không chứng minh âm thanh thực tế đầy đủ.

Định dạng ưu tiên AAC/M4A; nếu encoder không hỗ trợ hoặc lỗi thì lưu WAV.
Bản PCM đọc được ngắn dưới 2 giây bị bỏ; WAV không đọc được định dạng nhưng còn
payload được giữ dưới dạng WAV. Nếu cả hai cách lưu lỗi, giữ tệp tạm trong cache
ứng dụng và báo lỗi. Không tự xóa cache khi đang cần cứu bản ghi lỗi.

## Phạm vi và giới hạn

- Dựa trên cơ chế cuộc gọi 1–1 của các mẫu đã tải. Chưa kiểm thử cuộc gọi nhóm,
  chuyển audio/video, Bluetooth, loa ngoài hoặc mất mạng rồi kết nối lại.
- REC/logo chỉ nằm trong cửa sổ gọi; không thêm quyền overlay toàn hệ thống.
  Thu nhỏ/đóng view bỏ chỉ báo trên view đó, recorder tiếp tục theo vòng đời call.
- Tắt công tắc hủy yêu cầu chờ và dừng ghi đang chạy. Bật lại sau khi cuộc gọi đã
  kết thúc không tự khởi động recorder.
- Chờ trạng thái kết nối và peer native; nếu không thể xác nhận thì không ghi.
  Cơ chế poll có giới hạn 40 lần, cách nhau 250 ms mỗi đợt callback trạng thái.
- Giới hạn và hiện tượng trong upstream vẫn cần thử thực tế: recorder native có
  thể ngừng khi chuyển video hoặc reconnect. Chưa khẳng định ghi đủ hai chiều.
- Đọc tên hiển thị từ model cuộc gọi native (`b(Context)` rồi `d()` dự phòng);
  không tự truy vấn Contacts Provider, thêm quyền danh bạ hoặc lưu ID liên hệ.
  Tên xuất hiện trong filename/MediaStore và toast báo đã lưu, không có logger
  hoặc chức năng gửi bản ghi lên mạng. Tệp MediaStore là file âm thanh trên bộ nhớ máy.

## Tên file từ 0.7.0

Tên được chụp tại lúc bắt đầu mỗi đoạn ghi, giữ riêng trong biến trạng thái recording;
khi dừng, saver task nhận bản sao tên/chiều/thời gian của đoạn đó. Không tra lại tên
khi đang lưu sau khi cuộc gọi đã kết thúc. Tên được chuẩn hóa Unicode NFC, đổi
khoảng trắng thành gạch dưới, bỏ ký tự không hợp lệ/điều khiển và giới hạn 40 code
point để không cắt đôi emoji. File cũ không được tự đổi tên. WAV dự phòng dùng
cùng quy tắc tên. Chưa xác minh hai hàm tên native trên APK thật; nếu không gọi
được thì tiếp tục ghi/lưu tên dự phòng, không làm hỏng recording vì thiếu tên.

## Bài nghiệm thu trên điện thoại (chưa thực hiện)

| Tình huống | Kết quả cần kiểm |
| --- | --- |
| Chỉ chọn Cài đặt TP75 | Có dòng TP75, không có công tắc ghi âm |
| Chọn ghi âm, chưa bật công tắc | Cuộc gọi không có REC, không tạo file |
| Tên có dấu, tên dài, thiếu tên | File mới có tên hiển thị phù hợp hoặc call dự phòng; không mất bản ghi do ký tự tên |
| Hai cuộc gọi liên tiếp/đổi người gọi khi saver đang chạy | Mỗi file giữ tên/chiều/thời gian của đúng đoạn ghi |
| Gọi đi và nhận cuộc gọi đã kết nối | Logo đỏ, REC tăng, kết thúc có file nghe được hai chiều |
| Đổ chuông rồi hủy / cuộc gọi nhỡ | Không ghi/không tạo file audio |
| Tắt khi đang ghi, đợi lưu | Logo khôi phục, REC mất, file là đoạn vừa thu |
| Bật lại khi đang kết nối | Tạo đoạn mới, không ghi trùng song song |
| Bật lại sau kết thúc | Không ghi khi không có cuộc gọi |
| Hai cuộc gọi liên tiếp | Không lẫn đoạn, không tự chạy bởi callback cũ |
| Thu nhỏ, mở lại, xoay màn hình | REC bám timer thoại/video khi hiển thị; không nhân bản; nghe file để kiểm liên tục |
| Vị trí REC / kết thúc ghi | REC dưới thời gian, không đè HD; nội dung phía dưới không bị chồng; tắt/dừng trả bố cục cũ |
| Sáng/tối | Icon TP75 xanh theo dòng Quyền riêng tư, không đen; trang TP75 kín màn, đúng màu, không nền mờ; REC đọc được |
| Vào trang TP75 và quay lại | Tiêu đề/nút quay lại hiện đủ; Back hệ thống và nút quay lại về Zalo, không đổi công tắc; kiểm cả điều hướng cử chỉ |
| Encoder không hỗ trợ / lưu thất bại | WAV dự phòng hoặc thông báo lỗi; không báo thành công giả |
| Bluetooth, loa ngoài, chuyển video/reconnect | Ghi kết quả thực tế; hiện chưa bảo đảm hỗ trợ |

Đã có kiểm tra JVM cho palette icon nền sáng/tối, state guard, WAV parser và nạp bundle/dependency. Chưa có
APK Zalo/thiết bị Android để chạy bài nghiệm thu này. Không dùng các test JVM làm
bằng chứng phần native recorder, MediaCodec, màu icon hoặc overlay đã chạy đúng.
