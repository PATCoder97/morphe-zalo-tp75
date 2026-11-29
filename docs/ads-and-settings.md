# Quảng cáo và giao diện TP75 0.8.0

## Cài đặt và phạm vi

Nhắm Zalo 26.11.01 ARM64 / versionCode 261101901 / Android 10+. Trong Morphe tải
lại nguồn TP75, chọn các patch dưới đây và patch **APK/APKM Zalo gốc**. Không trộn
với patch trùng mục đích của nguồn khác trong cùng lượt thử. Patch quảng cáo kéo
theo Cài đặt TP75 và tương thích signer, không yêu cầu chọn ghi âm.

| Patch trong Morphe | Công tắc trong Cài đặt TP75 | Mặc định |
| --- | --- | --- |
| Ẩn quảng cáo Tin nhắn | Ẩn quảng cáo Tin nhắn | Bật |
| Ẩn quảng cáo Nhật ký | Ẩn quảng cáo Nhật ký | Bật |
| Ẩn đề xuất Zalo Video | Ẩn đề xuất Zalo Video | Bật |
| Lọc thông báo Nhật ký và Video | Lọc thông báo Nhật ký và Video | Bật |

Chỉ các tính năng đã đưa vào APK mới xuất hiện. Ví dụ chỉ chọn ghi âm thì không
hiện nhóm quảng cáo; chỉ chọn quảng cáo thì không hiện nhóm cuộc gọi. Các công tắc
nhớ trạng thái trong dữ liệu Zalo, không cần patch lại chỉ để đổi bật/tắt. Xóa dữ
liệu/gỡ app có thể làm mất lựa chọn. Ghi âm vẫn mặc định tắt như bản trước.

## Thao tác

1. Mở Cá nhân → Cài đặt → Cài đặt TP75. Trang toàn cửa sổ có nút quay lại;
   bố trí nhóm theo chức năng đã chọn. Theo mẫu Tin nhắn Zalo: tiêu đề nhóm xanh,
   tùy chọn không có icon trái, công tắc native bên phải và vạch ngăn mảnh.
2. Bật/tắt từng mục. Công tắc, dòng/title/subtitle và nhóm inflate từ XML Tin nhắn gốc của Zalo;
   trang chạy bằng BaseSettingView, không có UI dự phòng tự vẽ. Nút Back và nút quay lại giữ
   lựa chọn; không có bước Lưu riêng.
3. Với Tin nhắn/Nhật ký/Video: tải lại danh sách, ra vào tab hoặc mở lại Zalo.
   Danh sách đang cache có thể chưa thay đổi ngay. Tắt công tắc rồi tải lại phải
   cho nội dung hợp lệ trở lại; không xóa bài/tin/media khỏi tài khoản.
4. Lọc thông báo áp dụng cho **thông báo mới** đi vào hai nhánh SOCIAL_STORY và
   ZALO_VIDEO: có thể gồm lượt thích/bình luận Nhật ký, Story và nhắc Zalo Video.
   Không hứa chỉ lọc quảng cáo thương mại. Không tự xóa thông báo đang nằm trong
   khay, không khôi phục thông báo đã lọc khi tắt.
5. Kiểm tra tin nhắn/cuộc gọi thử và các nội dung thường. Nếu có mục biến mất sai,
   tắt riêng công tắc rồi tải lại/mở lại Zalo; ghi versionCode, thao tác và kết quả.
   Nếu patcher báo không khớp fingerprint, dừng và giữ log, không ép áp dụng.

## Cách lọc và giới hạn

- Tin nhắn: bỏ bước chèn thẻ `zinstant_ads` khi bật; không ẩn chat OA hoặc cả danh sách.
- Nhật ký: bỏ item có trường kiểu `c == 0x51` khỏi bản sao danh sách. Giữ item thường,
  đối tượng lạ/null, không sửa danh sách nguồn hoặc con trỏ phân trang. Không bảo đảm
  chặn mọi hình thức tài trợ do máy chủ bổ sung trong tương lai.
- Đề xuất Video: chỉ bỏ bind cho holder có section video đề xuất `u1`. Không chặn
  toàn bộ bài video. Lưu/khôi phục chiều cao và visibility khi holder được tái sử dụng
  cho nội dung thường hoặc công tắc tắt; hiệu lực cần native rebind/tải lại.
- Thông báo: gate runtime tại hai nhánh Story/Video; bật thì thoát trước khi post,
  tắt thì chạy lại nguyên lệnh gán channel trước đường post. Không sửa nhánh MESSAGE,
  CALL, kết bạn, sinh nhật. Các nhánh thông báo mới/khác có thể vẫn xuất hiện.
- Không thêm quyền, dịch vụ VPN, lọc DNS, mạng tải mã, tắt analytics hay ẩn OA.

## Kiểm tra nghiệm thu trên điện thoại (chưa thực hiện)

| Tình huống | Kết quả cần kiểm |
| --- | --- |
| Chọn một/tất cả/không chọn patch quảng cáo | Chỉ có đúng công tắc cho các patch đã áp dụng |
| Bật/tắt quảng cáo Tin nhắn rồi tải lại | Thẻ quảng cáo thay đổi; chat cá nhân/nhóm/OA vẫn tra cứu được |
| Bật/tắt Nhật ký rồi tải lại/phân trang | Bài quảng cáo mục tiêu bị ẩn/hiện lại, bài thường vẫn tải tiếp |
| Bật/tắt đề xuất video và cuộn/tải lại | Section đề xuất ẩn/hiện lại; video thường không bị ẩn, không để view cao 0 khi tái sử dụng |
| Bật lọc Story/Video | Thông báo mới thuộc hai channel không hiện; tin nhắn, cuộc gọi và kết bạn thử vẫn có |
| Tắt lọc Story/Video | Thông báo mới trở lại theo cài đặt gốc Zalo, không cần patch lại |
| Sáng/tối, Việt/Anh, chữ lớn | Đọc được nhãn/note, công tắc dùng được, cuộn đủ nội dung, nút quay lại không đè system bar |
| Quay lại/mở lại, khởi động lại Zalo | Lựa chọn còn giữ, ghi âm và REC của bản trước không thay đổi |

Đã có kiểm tra JVM cho policy danh sách/holder, từ chối nhánh thông báo không hợp lệ,
chèn gate giữ branch và gán channel khi tắt, nạp 13 patch và dependency. Compile
và test fixture không chứng minh các fingerprint khớp APK thật hoặc UI đã đúng.
Chưa có thiết bị/APK Zalo để chạy bài nghiệm thu này.
