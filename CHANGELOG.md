# Changelog

## Sửa metadata nguồn — 2026-11-29

- Bỏ đuôi `Z` ở `created_at` để Morphe đọc được bằng `LocalDateTime.parse`.
- Cung cấp nhánh `dev` cho tùy chọn Bản vá phát hành trước.
- Giữ nguyên mã patch và checksum bản `.mpp` 0.1.0 đã phát hành.

## 0.1.0 — 2026-11-29

- Thêm mục TP75 Settings trong Cài đặt Zalo và hộp thông tin riêng.
- Kèm dependency ẩn cho tương thích signer ARM64, dựa trên Nezumi v1.8.1.
- Chỉ target Zalo 26.11.01 ARM64 / versionCode 261101901 / Android 10+.
- Đã build và kiểm tra nạp bundle trên JVM; chưa kiểm thử trên Android.
