# Hướng dẫn triển khai lên VPS (Ubuntu 24.04 LTS)

Tài liệu này hướng dẫn các ông cách đưa app từ máy local lên "chinh chiến" thực tế trên một con VPS Ubuntu. Tôi sẽ dùng combo kinh điển: **Nginx + SSL Certbot**.

---

## Lựa chọn Reverse Proxy

Tại sao phải dùng Reverse Proxy? Vì chúng ta không bao giờ nên expose trực tiếp port `8080` của Java ra internet. Nó không an toàn và không hỗ trợ HTTPS tốt.

### Bảng so sánh nhanh

| Tiêu chí | Nginx | Caddy | Traefik |
|---|---|---|---|
| **SSL tự động** | Cần cài Certbot | ✅ Có sẵn | ✅ Có sẵn |
| **Cấu hình** | Phức tạp (Text) | ✅ Rất dễ | Vừa phải (YAML/Labels) |
| **Hiệu năng** | Cực cao | Cao | Vừa phải |
| **Phù hợp cho** | Hệ thống lớn, ổn định | Dự án cá nhân, portfolio | Microservices, Docker Swarm |

---

## Lộ trình triển khai khuyên dùng: Nginx + Certbot

Tôi chọn **Nginx** vì nó là "vua" về sự ổn định và cộng đồng hỗ trợ cực lớn như anh em cũng đã biết rồi hí.

### Bước 1: Cài đặt Nginx lên máy Host (VPS)
```bash
sudo apt update
sudo apt install nginx -y
sudo systemctl enable nginx --now
```

### Bước 2: Mở Firewall UFW
```bash
sudo ufw allow 'Nginx Full'
sudo ufw allow 'OpenSSH'
sudo ufw enable
```

### Bước 3: Cấu hình Nginx
Tạo file config tại `/etc/nginx/sites-available/app.conf`:

```nginx
server {
    listen 80;
    server_name domain_cua_cac_ong.com;

    location / {
        proxy_pass http://127.0.0.1:8080; # Đẩy traffic vào Spring Boot container
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Hardening Header bảo mật
        add_header X-Frame-Options "SAMEORIGIN" always;
        add_header X-XSS-Protection "1; mode=block" always;
        add_header X-Content-Type-Options "nosniff" always;
    }
}
```

Kích hoạt config và restart Nginx:
```bash
sudo ln -s /etc/nginx/sites-available/app.conf /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl restart nginx
```

### Bước 4: Cài SSL miễn phí (Certbot)
```bash
sudo apt install certbot python3-certbot-nginx -y
sudo certbot --nginx -d domain_cua_cac_ong.com
```
*Certbot sẽ tự động sửa file Nginx của các ông để ép traffic chạy qua HTTPS.*

---

## Setup dự án trên VPS

### 1. Clone code và phân quyền
```bash
cd /var/www
git clone https://github.com/user/Springboot-Project.git
cd Springboot-Project
chmod +x scripts/*.sh
```

### 2. Cấu hình biến môi trường
```bash
cp .env.example .env
nano .env
```
Các ông **BẮT BUỘC** phải đổi:
* `DB_PASSWORD`: Đặt pass siêu khó.
* `JWT_SECRET`: Chuỗi ngẫu nhiên dài trên 32 ký tự.
* `JWT_COOKIE_SECURE=true`: Vì chúng ta đã có SSL ở bước trên.

### 3. Chạy Docker Production
```bash
./scripts/start.sh prod
```

---

## Tự động hóa vận hành

Dùng `cron` để backup database và dọn rác hàng ngày:
```bash
crontab -e
```

Thêm 2 dòng này vào cuối:
```cron
# Backup lúc 2h sáng tùy anh em
0 2 * * * cd /var/www/Springboot-Project && ./scripts/backup.sh >> /var/log/app_backup.log 2>&1

# Dọn rác lúc 3h30 sáng cũng tuy anh em quyết định
30 3 * * * cd /var/www/Springboot-Project && ./scripts/cleanup.sh >> /var/log/app_cleanup.log 2>&1
```
---
**VPS mà lên! Thì tận hưởng hệ thống chạy vèo vèo thoai!**