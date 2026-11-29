# Ảnh, liên kết và quyền riêng tư — TP75 0.5.0

Tham khảo Nezumi v1.8.1 tại commit đã ghi trong THIRD-PARTY-NOTICES. Chỉ khai báo
Zalo 26.11.01 ARM64 / versionCode 261101901 / Android 10+. Chưa kiểm thử APK thật.

| Tên bản vá trong Morphe | Nhóm trong Cài đặt TP75 | Công tắc ban đầu |
| --- | --- | --- |
| Gửi ảnh chất lượng gốc | Ảnh và liên kết | Tắt |
| Mở liên kết bằng trình duyệt ngoài | Ảnh và liên kết | Tắt |
| Ẩn trạng thái đang soạn tin | Riêng tư khi nhắn tin | Tắt; đã có từ 0.4.0 |
| Ẩn trạng thái đã xem | Riêng tư khi nhắn tin | Tắt |

Các bản vá được chọn sẵn trong Morphe; công tắc chạy trong Zalo vẫn có mặc định
riêng như bảng. Chỉ hiện công tắc của bản vá đã chọn. Các khóa cũ được giữ nguyên.

## Cài đặt

1. Tải lại nguồn TP75 trong Morphe, chọn các bản vá cần dùng. Chúng kéo theo
   **Cài đặt TP75** và phần tương thích signer.
2. Vá APK/APKM **gốc** đúng phiên bản. Không ghép bản vá trùng mục đích từ nguồn khác.
3. Cài bản thử, vào Cá nhân → Cài đặt → **Cài đặt TP75**, bật từng mục cần dùng.
   Không có bước Lưu riêng. Quay lại/mở lại phải còn lựa chọn.

## Gửi ảnh chất lượng gốc

Bật công tắc để cho phép tùy chọn gốc và đặt mặc định của bộ chọn ảnh native.
Giữ các lựa chọn chất lượng khác; không chuyển ảnh thành tệp đính kèm.
Mở lại cuộc trò chuyện/bộ chọn ảnh nếu chất lượng cũ đang được cache. Khi tắt,
các predicate, resolver và nhánh HD lại đi theo mã gốc, nhưng lựa chọn đã cache
trong chat có thể cần đóng/mở lại Zalo.

Theo Nezumi, phần này sửa hai predicate native được bộ chọn/chất lượng ảnh dùng
chung và nhánh giảm chất lượng ORIGINAL → HD; TP75 đặt cả ba phần sau công tắc.
Chưa có bằng chứng thử các luồng khác sử dụng chung predicate. Không bảo đảm máy
chủ giữ nguyên từng byte, metadata hoặc định dạng ảnh; cần kiểm ảnh phía nhận.

## Mở liên kết bằng trình duyệt ngoài

Cần **cả hai** lựa chọn:

1. Cài đặt TP75 → Ảnh và liên kết → bật **Mở liên kết bằng trình duyệt ngoài**.
2. Cài đặt Zalo → Quyền riêng tư → Chọn cách mở link → **Mở bằng trình duyệt web**.

Giữ lựa chọn Mở bằng Zalo hoặc tắt công tắc TP75 thì chạy luồng gốc. Hook bao phủ
link chat/OA, thẻ xem trước video, Nhật ký/bình luận, bảng nhóm/My Cloud và đường
mở link sau quét QR mà Nezumi nhận diện. Cơ chế xử lý deeplink và bước xác nhận QR
vẫn đi trước hook nơi có trong mã gốc.

Chỉ URL HTTP/HTTPS có host hợp lệ mới được chuyển cho bộ mở trình duyệt của Zalo.
`zalo.me`, `zaloapp.com` và tên miền con giữ trong Zalo. URL không hợp lệ, scheme
khác hoặc không tìm được Activity quay về luồng gốc. Không gửi link đến dịch vụ
trung gian; trình duyệt được mở sẽ truy cập trang theo thao tác của người dùng.

## Ẩn đang soạn và ẩn đã xem

Hai công tắc độc lập. Ẩn đang soạn chặn tín hiệu bắt đầu soạn gửi đi ở chat cá
nhân/nhóm; giữ nhánh kết thúc soạn. Ẩn đã xem chặn tín hiệu seen ở các command
107/203, giữ đường delivery ACK (tín hiệu giao tin). Không thay tín hiệu của
người khác, không thu hồi trạng thái đã xem đã gửi trước đó và không bảo đảm
ẩn các luồng tương lai/khác mà fingerprint hiện tại không nhận diện.

Khi chọn bản vá ẩn đã xem còn có **Hiện nút Đánh dấu đã xem**, mặc định bật.
Nút chỉ xuất hiện trên thanh chat khi bật ẩn đã xem, bật hiển thị nút và host
cho phép. Mở lại cuộc trò chuyện sau khi đổi công tắc hiển thị.

Bấm nút để chủ động yêu cầu gửi đã xem cho tin đến mới nhất của cuộc trò chuyện.
Helper đọc ID/metadata ACK và snapshot danh sách tin của chat, gọi cơ chế native
của Zalo, rồi yêu cầu xóa trạng thái chưa đọc cục bộ nếu lời gọi gửi trả về bình
thường. Không ghi log hoặc lưu nội dung tin. Thông báo “Đã yêu cầu gửi” không
chứng minh máy chủ đã nhận; cần xác nhận ở tài khoản phía kia.

Bypass chỉ có hiệu lực trên thread gửi thủ công, được khôi phục khi kết thúc
hoặc lỗi. Chưa chứng minh mọi bước native thực thi đồng bộ; nếu có bước gửi trên
thread khác, cần kiểm tra thực tế để xác nhận nút thủ công hoạt động đầy đủ.

## Bài nghiệm thu trên thiết bị (chưa thực hiện)

| Tình huống | Kết quả cần kiểm |
| --- | --- |
| Chọn riêng từng bản vá và chọn cả bốn | Chỉ hiện đúng công tắc; không chèn trùng mục |
| Bật ảnh gốc, mở chat/bộ chọn mới | Có lựa chọn gốc, mặc định gốc; vẫn đổi xuống chất lượng khác được |
| Gửi ảnh tới tài khoản thử | Đối chiếu kích thước/độ phân giải phía nhận, gửi ảnh thường và nhiều ảnh vẫn hoạt động |
| Tắt ảnh gốc và mở lại chat | Bộ chọn và gửi ảnh đi theo lựa chọn gốc Zalo |
| Link ngoài: TP75 tắt hoặc Zalo chọn mở trong app | Chạy luồng gốc |
| Link ngoài: cả hai lựa chọn bật | Thử chat, thẻ video, Nhật ký, bình luận, bảng nhóm, My Cloud và QR; mở trình duyệt |
| Link zalo.me/zaloapp.com hoặc scheme khác | Giữ luồng Zalo, không ép chuyển ra trình duyệt |
| Ẩn đang soạn bật/tắt, chat cá nhân/nhóm | Phía kia thấy tín hiệu tương ứng; gửi/nhận tin bình thường |
| Ẩn đã xem bật | Phía kia không nhận seen mới; delivery ACK vẫn có |
| Ẩn đã xem tắt | Seen trở lại cho tin mới theo cài đặt Zalo |
| Bấm Đánh dấu đã xem khi đang ẩn | Phía kia nhận seen được yêu cầu, badge cục bộ cập nhật; tin tiếp theo vẫn được ẩn |
| Ẩn nút, đổi chat/đóng mở lại | Nút biến mất, không có nút trùng hoặc tác động nhầm chat |
| Mất mạng/không có tin đến hợp lệ | Không khẳng định đã gửi thành công; xác nhận lại ở phía nhận sau kết nối |
| Sáng/tối, Việt/Anh, chữ lớn | Nhãn đọc được, switch dùng được, Back đúng màn và lựa chọn được giữ |

Nếu sai hành vi, tắt riêng công tắc, mở lại Zalo và giữ versionCode/thao tác để
đối chiếu. Nếu fingerprint/guard báo không khớp, dừng patch, không ép áp dụng.

Kiểm tra JVM bao phủ URI/domain, bypass lồng nhau/lỗi/thread khác; fixture thực
thi nhánh injected cho seen/delivery/callback/bypass, ảnh gốc bật/tắt/nhảy vào
fallback và external-open trả về luồng gốc/từ chối vị trí bị branch nhảy vào.
Các fixture không thay thế kiểm tra fingerprint, upload, ACK máy chủ hoặc UI Android.
