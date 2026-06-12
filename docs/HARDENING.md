# Hướng dẫn Hardening hệ thống (Làm cứng)

Hardening là quá trình "làm cứng" hệ thống để giảm thiểu rủi ro bị tấn công. Dưới đây là các kỹ thuật tôi đã áp dụng từ mức Container đến mức hệ điều hành Host.

---

## Hardening Container Docker

### 1. Ép buộc chạy Non-Root
Tôi cấu hình Dockerfile để tạo ra user `appuser`:
```dockerfile
RUN addgroup -S appgroup -g 10001 && \
    adduser -S appuser -u 10001 -G appgroup
USER appuser
```
* **Lý do**: Mặc định Docker chạy quyền `root`. Nếu kẻ tấn công chiếm được container và thoát ra ngoài (breakout), chúng sẽ có quyền root trên máy VPS của các ông. Dùng UID `10001` đảm bảo kẻ tấn công bị nhốt trong một cái lồng không có quyền quản trị.

### 2. Cấm Mount Docker Socket
* **Nguyên tắc**: Tuyệt đối không mount `/var/run/docker.sock` vào container ứng dụng.
* **Rủi ro**: Nếu mount file này, ứng dụng của các ông có quyền ra lệnh cho Docker Daemon tạo ra các container mới với quyền root và mount ngược lại ổ cứng của máy host. Đây là "chìa khóa" cho hacker.

### 3. Root Filesystem Read-Only (Khuyên dùng)
Để app không bị sửa đổi code lúc runtime, các ông có thể bật chế độ chỉ đọc cho toàn bộ filesystem:
```yaml
services:
  app:
    read_only: true
    tmpfs:
      - /tmp:uid=10001,gid=10001,mode=1777
```

---

## Hardening JVM (Spring Boot)

Spring Boot chạy trên máy ảo Java, tôi đã cấu hình các tham số tối ưu trong `Dockerfile`:

### 1. Nhận biết tài nguyên (Memory Awareness)
```env
JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0"
```
* **Tại sao**: Các bản Java cũ không biết mình đang chạy trong container, nó sẽ nhìn vào tổng RAM của máy chủ (VD: 16GB) thay vì giới hạn của Docker (VD: 1GB). Điều này dẫn đến việc JVM cấp phát bộ nhớ quá đà và bị Docker "giết" ngay lập tức (`OOM Killer`). `MaxRAMPercentage` giúp JVM tự điều chỉnh theo giới hạn của Docker.

### 2. Tự sát khi hết bộ nhớ (Exit On OOM)
```env
-XX:+ExitOnOutOfMemoryError
```
* **Lý do**: Khi Java bị tràn bộ nhớ, nó thường rơi vào trạng thái "sống dở chết dở" (zombie), không xử lý được request nhưng process vẫn chạy. Tôi ép nó tắt ngay lập tức để Docker có thể khởi động lại một container mới sạch sẽ.

---

## Hardening hệ điều hành (VPS Host)

Bảo vệ máy chủ chạy Ubuntu 24.04 LTS:

### 1. Cấu hình Firewall (UFW)
Chỉ mở những gì thực sự cần thiết:
```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 80/tcp     # HTTP
sudo ufw allow 443/tcp    # HTTPS
sudo ufw allow 22/tcp     # SSH (Nên giới hạn IP của các ông)
sudo ufw enable
```

### 2. Bảo mật SSH
Sửa file `/etc/ssh/sshd_config` để ngăn chặn các đợt scan pass:
```ini
# Cấm đăng nhập bằng mật khẩu, chỉ dùng SSH Key
PasswordAuthentication no

# Cấm root đăng nhập trực tiếp
PermitRootLogin no

# Đổi port SSH (VD: 2222) để giảm 99% các bot tự động scan port 22
Port 2222
```

### 3. Cài đặt Fail2Ban
Tự động chặn các IP có hành vi dò mật khẩu SSH hoặc tấn công web:
```bash
sudo apt update && sudo apt install fail2ban -y
sudo systemctl enable fail2ban --now
```
---
**Hardening là một hành trình, không phải đích đến. Hãy luôn cập nhật hệ thống thường xuyên hí!**
