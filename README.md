# Session20_1 - Employee Management Security Module

## Báo cáo ngắn

### 1. Khác biệt giữa Access Token và Refresh Token
- **Access Token**: dùng để gọi các API nghiệp vụ, thời gian sống ngắn (ví dụ 15 phút). Token này nên được gửi qua header `Authorization: Bearer <token>` và chỉ dùng cho truy cập tức thời.
- **Refresh Token**: dùng để xin cấp lại Access Token mới khi Access Token hết hạn, thời gian sống dài hơn (ví dụ 7 ngày). Refresh Token không nên dùng trực tiếp để gọi API nghiệp vụ.

### 2. Rủi ro khi token bị lộ
- Nếu **Access Token** bị lộ, kẻ tấn công chỉ có thể dùng trong thời gian ngắn còn hiệu lực.
- Nếu **Refresh Token** bị lộ, kẻ tấn công có thể xin Access Token mới trong thời gian dài hơn, nên đây là token cần bảo vệ kỹ hơn.

### 3. Cơ chế phòng ngự bằng bảng `tokens`
- Mỗi token được lưu trong DB với các cờ `revoked` và `expired`.
- Khi đăng xuất, hệ thống cập nhật toàn bộ token còn hiệu lực của nhân viên đó sang `revoked = true` và `expired = true`.
- Bộ lọc JWT không chỉ kiểm tra chữ ký và thời hạn của JWT mà còn đối soát với DB để đảm bảo token chưa bị thu hồi.
- Nhờ vậy, token bị lộ có thể bị vô hiệu hóa sớm thông qua DB mà không cần xóa cứng dữ liệu, phù hợp yêu cầu audit log.

## Tài khoản mẫu
- Username: `admin`
- Password: `admin123`

## Endpoint chính
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

