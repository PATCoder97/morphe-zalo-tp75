> **0.8.0** thay UI tự dựng bằng native BaseSettingView và XML template của Zalo.
> Guard kiểm ABI native trước khi đổi superclass placeholder; không sửa lớp base
> dùng chung hoặc thêm quyền/manifest component. Host chỉ được chuyển bằng weak
> reference giữa hai lệnh hook liên tiếp, rồi giữ theo vòng đời dòng UI.
> APK ARM64 SDK24 tải từ APKPure được xác minh chữ ký; xem
> [nguồn/phân tích](native-settings-audit.json), [giao diện](settings-appearance.md),
> [kết quả kiểm tra](verification-0.8.0.json). Không khẳng định render khớp 100%
> hoặc APK đã vá an toàn tuyệt đối từ kiểm tra tĩnh.

> **0.7.0** đọc tên hiển thị từ model cuộc gọi Zalo để đặt tên file ghi âm mới.
> Tên được giữ trong trạng thái của đoạn ghi và saver task, ghi trong filename,
> MediaStore và toast báo lưu. Không tự truy vấn Contacts Provider hoặc thêm quyền
> danh bạ/ID liên hệ/logger/upload. Các mô tả bản trước “không lấy tên liên hệ”
> không áp dụng cho tính năng đặt tên mới. [Hướng dẫn](call-recording.md),
> [kiểm tra tĩnh](verification-0.7.0.json); chưa xác minh native trên Android.

> **0.6.3** bỏ lệnh vẽ gạch dưới mục TP75; chỉ giữ divider phía trên.
> Không đổi font, hook tính năng hoặc quyền. [Kiểm tra tĩnh](verification-0.6.3.json);
> chưa xác minh Android.

> **0.6.2** sửa vị trí separator và cách lấy font tiêu đề theo ảnh người dùng.
> Chỉ đọc thuộc tính TextView trong cây view hiện tại, không thêm hook tính năng,
> quyền, mạng hoặc logger. [Kiểm tra tĩnh](verification-0.6.2.json);
> chưa chạy/chụp Android cho bản sửa này.

> **0.6.1** đổi cách dựng chữ theo thuộc tính TextView native và thêm divider
> dưới dòng cài đặt TP75 bằng foreground của dòng;
> không thêm hook tính năng, quyền hoặc API mạng. Build/kiểm tĩnh trong
> [verification-0.6.1.json](verification-0.6.1.json); chưa xác minh UI Android.

> **0.6.0** thêm clone tùy chọn trong Morphe (mặc định không chọn), đổi manifest,
> identity provider/permission/account và một số hằng self identity trong DEX.
> Không đổi namespace lớp, không sao chép dữ liệu hay phiên của bản gốc.
> Có fixture XML/validation; chưa kiểm APK rebuild/cài song song/đăng nhập trên Android.
> Trang cài đặt chuyển sang component Switch Zalo và fallback vẽ theo mẫu Nezumi,
> không thêm quyền, mạng hoặc logger. Xem [clone](clone-package.md),
> [giao diện](settings-appearance.md), [kết quả tĩnh](verification-0.6.0.json).

> **0.5.0** thêm ảnh gốc, mở link ngoài và ẩn đã xem/nút đánh dấu thủ công.
> Các hook/extension từ Nezumi được sửa và ghi nguồn; không chép DEX/logger.
> Hai predicate chất lượng native được thay kết quả khi công tắc ảnh gốc bật;
> các call site khác dùng chung predicate cần được thử trên APK thật.
> Mở link gọi bộ mở trình duyệt host; `java.net.URI` chỉ dùng parse, không kết nối.
> Nút đánh dấu tham khảo snapshot/metadata ACK trong chat và yêu cầu native gửi seen.
> Do đó không áp dụng tuyên bố “không đọc hội thoại” của các bản cũ cho helper mới.
> Không log/lưu nội dung tin hay thêm dịch vụ trung gian. Bypass giới hạn thread.
> Xem [hướng dẫn và giới hạn](photos-links-and-privacy.md),
> [kết quả tĩnh](verification-0.5.0.json). Chưa chạy Android, chưa bắt lưu lượng hoặc quét antivirus.

> **0.4.1** chỉ chỉnh trang cài đặt theo ảnh Tin nhắn Zalo của người dùng.
> Không đổi hook, khóa preference hoặc mặc định tính năng. Build/JVM và quét tĩnh
> [verification-0.4.1.json](verification-0.4.1.json) đã chạy; chưa kiểm UI trên Android.

> **0.4.0** thêm ba hook tham khảo Nezumi v1.8.1: ẩn hộp Doanh nghiệp/Media
> và chặn tín hiệu đang soạn tin gửi đi khi công tắc bật (mặc định tắt).
> Không chép DEX upstream. Các tùy chọn dùng preference cục bộ; không thêm quyền,
> SDK hay API mạng. Có fixture kiểm tra gate typing và kiểm DEX trong
> [verification-0.4.0.json](verification-0.4.0.json). Đây là rà soát tĩnh,
> chưa phải kết quả kiểm thử APK/Android hoặc bảo đảm không có malware.

> **0.3.0:** thêm hook quảng cáo và hai nhánh thông báo Story/Video có công tắc
> runtime, theo mã nguồn Nezumi/Zeldris đã ghi nhận. Không thêm mạng, quyền hay logger.
> Chỉ quét/tĩnh và test fixture; chưa audit/chạy APK Zalo đã áp dụng các hook mới.
> Xem [phạm vi và bài nghiệm thu](ads-and-settings.md).

> **0.2.1:** đổi UI sang trang toàn cửa sổ theo mô hình Nezumi, lấy palette từ vùng
> leading icon đã render trong bộ nhớ, không chụp màn hình hoặc gửi hình ảnh. Giữ
> nguyên cơ chế ghi âm; kiểm tra JVM/palette không xác minh được UI Android thực tế.

> **0.2.0 thay đổi phạm vi:** bổ sung ghi âm cuộc gọi qua PeerJNI và xuất file qua
> MediaStore/MediaCodec, preference tự ghi mặc định tắt; logo đỏ/REC. Không có logger
> upstream hoặc chức năng mạng. Báo cáo 0.1.0 bên dưới không phải kiểm toán 0.2.0.
> Xem [hướng dẫn và giới hạn ghi âm](call-recording.md); chưa kiểm thử Android.

> Báo cáo dưới đây áp dụng **0.1.0**. Bản **0.1.1** đổi extension giao diện sang
> widget native, thêm reflection gọi setter của Zalo và đọc tài nguyên icon/theme.
> Đã build/kiểm tra JVM; không có bằng chứng rebuild độc lập cho 0.1.1 hoặc kiểm
> thử Android. SHA-256 0.1.1 nằm trong checksum asset release.

# Rà soát TP75 0.1.0 — 29/11/2026

Đối tượng: tệp release `tp75-patches-0.1.0.mpp` có SHA-256:

```text
17cf5073692f2a9c47c3d651ea4667b9cb03b8b6054081e0451835b158ae9e47
```

Đã đọc toàn bộ ba tệp mã chức năng và build script, diff phần native với Nezumi
v1.8.1, parse hai DEX, giải mã TP75 bằng JADX và build lại trong thư mục tạm chỉ từ
source. Bản build lại **trùng từng byte** với artifact trên; xem
[rebuild-result.json](rebuild-result.json). Đây là kiểm chứng bằng cùng toolchain,
không phải kiểm chứng compiler độc lập.

Bundle có 12 entry ZIP, DEX patch 9 lớp, DEX extension 3 lớp thuộc namespace TP75.
Không thấy URL HTTP(S), lời gọi mạng, runtime shell, tải/nạp mã động hoặc native
binary nhúng trong phần TP75 theo các nhóm API đã kiểm tra. Chưa tìm thấy bằng
chứng malware; không coi kết quả tìm từ khóa hay checksum là chứng nhận an toàn.

Code lấy từ Nezumi gồm fingerprint/hook menu và thuật toán sửa một word ARM64 của
thư viện signer. Extension giao diện được viết riêng. Không đóng nguyên bundle,
logger, ghi âm, microG, Drive hoặc SDK quảng cáo từ upstream vào TP75.

JADX có cảnh báo tái dựng control flow ở hook Kotlin; Java decompile không phải
bản nguồn chính xác. Source, DEX inventory và rebuild là các bằng chứng bổ sung.

Chưa chạy trên Android, patch APK Zalo thật, bắt lưu lượng, quét antivirus hoặc
audit toàn bộ compiler/Morphe/dependency. Artifact chưa ký chữ ký bundle; người
cài cần kiểm tra nguồn phát hành và checksum. Các kết luận trên không tự áp dụng
cho phiên bản khác hoặc cho toàn bộ các gói upstream.

Ghi chú: thông báo bên thứ ba nhúng trong artifact mô tả Desktop JAR là “D8 tool”
chưa chính xác. Script thực tế dùng Desktop JAR làm classpath và D8 từ Android SDK
36.0.0. Giữ artifact đã rà soát nguyên trạng trong release này.
