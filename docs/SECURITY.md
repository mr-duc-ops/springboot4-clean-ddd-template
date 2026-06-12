# Chính sách bảo mật (Security Policy)

Tài liệu này trình bày các nguyên tắc bảo mật, hardening (làm cứng) container và quy trình xử lý lỗ hổng mà tôi đã áp dụng cho dự án này.

---

## Nguyên tắc Hardening Container

Container được build theo tiêu chuẩn bảo mật cho môi trường VPS công cộng, nơi mà rủi ro bị tấn công là rất cao:

### 1. Giảm thiểu diện tích tấn công (Minimal Attack Surface)
* **Multi-Stage Builds**: Tôi compile code trong container JDK nặng, nhưng chỉ copy file `.jar` thành phẩm sang container JRE siêu nhẹ (`eclipse-temurin:21-jre-alpine`).
* **Không chứa công cụ build**: Container chạy thật (production) sẽ không có Maven, không có trình biên dịch hay debugger. Nếu kẻ tấn công đột nhập được vào, chúng cũng không có sẵn công cụ để compile các script phá hoại.

### 2. Chạy với User không có quyền root (Non-Root User)
* Container này **không chạy quyền root**. Tôi tạo user hệ thống `appuser` với UID `10001` để thực thi app.
* Đây là lớp phòng thủ cuối cùng: Ngay cả khi code Java bị dính lỗi RCE (Remote Code Execution), kẻ tấn công cũng không thể thực hiện các lệnh quản trị hoặc thoát ra (breakout) để chiếm quyền điều khiển máy VPS host.

### 3. Xử lý tiến trình Zombie & Tín hiệu (`tini`)
* Tôi dùng `tini` làm tiến trình khởi tạo (PID 1). Java mặc định không xử lý tốt các tín hiệu UNIX, dẫn đến:
  1. Tiến trình rác (zombie) tích tụ trong ram.
  2. App không nhận được tín hiệu `SIGTERM`, dẫn đến việc tắt đột ngột mà chưa kịp đóng các kết nối database an toàn.

---

## Bảo mật & Cô lập Database

PostgreSQL là nơi chứa dữ liệu nhạy cảm, nên tôi áp dụng nguyên tắc "Defense-in-depth":

### 1. Cô lập mạng hoàn toàn
* Dịch vụ PostgreSQL nằm trong mạng nội bộ (`db_network`) với cờ `internal: true`.
* **Zero Exposure**: Port `5432` **không** mở ra máy host ở môi trường Production. Database chỉ có thể được truy cập từ chính container ứng dụng trong cùng mạng ảo.
* Tin tặc không thể scan hay brute-force port `5432` từ internet.

### 2. Phân quyền file Backup khắt khe
* Các file backup được tạo ra bởi script sẽ được set quyền `600` (chỉ chủ sở hữu mới đọc được). Điều này ngăn các user khác trên máy host dòm ngó dữ liệu người dùng.

---

## Hardening Network & Cookie

JWT Token được truyền tải qua Cookie với cấu hình bảo mật tối đa:

* **HttpOnly**: JavaScript không thể đọc được Token (`document.cookie` sẽ trống). Chống hoàn toàn lỗi **XSS (Cross-Site Scripting)**.
* **Secure**: Chỉ gửi Cookie qua kênh HTTPS đã mã hóa.
* **SameSite=Strict**: Trình duyệt sẽ không gửi Token kèm theo các request từ trang web khác. Chống lỗi **CSRF (Cross-Site Request Forgery)** cực kỳ hiệu quả.

---

## Quản lý bí mật (Secrets)

* **Không Hardcode**: Mọi mật khẩu, chìa khóa JWT đều được nạp từ biến môi trường (`.env`).
* **Git Ignore**: File `.env` tuyệt đối không được đẩy lên GitHub. Tôi chỉ cung cấp file mẫu `.env.example`.

---

## Báo cáo lỗ hổng

Nếu các ông tìm thấy lỗ hổng bảo mật trong base này, **vui lòng không tạo Issue công khai trên GitHub**.

Hãy gửi báo cáo riêng cho tôi qua email để tôi xử lý trước khi công bố ra cộng đồng. Bảo vệ dự án cũng là bảo vệ uy tín của chính chúng ta hí.

Email của tôi nè: duch9707@gmail.com

Đọc đến đây rồi thì truy cập https://duc-huynh-2003.id.vn theo dõi tui hí, tại tui cũng hay viết blogs đồ rứa đó.