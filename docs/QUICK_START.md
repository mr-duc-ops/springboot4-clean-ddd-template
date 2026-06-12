# Hướng dẫn chạy dự án nhanh (Quick Start)

Dự án này hỗ trợ cả hai cách chạy: **Tự động (Docker)** và **Thủ công (Manual)**. Tôi khuyên các ông dùng Docker cho nó nhàn và chuẩn môi trường.

---

## Bước 1: Cấu hình biến môi trường
Trước khi chạy, các ông cần tạo file `.env` từ file mẫu. Đây là nơi chứa các value bí mật như mật khẩu DB, JWT Secret.

```bash
cp .env.example .env
```
*Lưu ý: Mở file `.env` lên và đổi mật khẩu cho an toàn hí!*

---

## Cách 1: Tự động hóa hoàn toàn (Docker - Khuyên dùng)
Tôi đã viết sẵn bộ script trong thư mục `scripts/` để các ông điều khiển hệ thống cực kỳ đơn giản.

### 1. Chạy môi trường Development (Cần Hot-reload)
```bash
./scripts/start.sh dev
```
- **App**: [http://localhost:8080](http://localhost:8080)
- **Database (Postgres)**: Port `5432` sẽ mở ở localhost để các ông dùng DBeaver hay TablePlus vào soi dữ liệu.

### 2. Chạy môi trường Production (Bảo mật cũng tương đối rồi)
```bash
./scripts/start.sh prod
```
- Cách này sẽ build image multi-stage, chạy non-root user và cô lập hoàn toàn với Database.

---

## Cách 2: Chạy thủ công (Manual)
Dành cho các ông muốn debug sâu hoặc không muốn dùng Docker cho App.

### 1. Khởi động PostgreSQL (Vẫn nên dùng Docker cho DB)
```bash
# Chỉ khởi động duy nhất container database
sg docker -c "docker compose -f docker-compose.yml -f docker-compose.dev.yml up db -d"
```

### 2. Chạy Spring Boot bằng Maven
Tôi có viết sẵn script ở `scripts/run.sh` để chạy trực tiếp ở terminal là nó tự load env. Khỏi phải lo set biến môi trường chi cho mệt.
Cụ thể nè:
```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```
---

## Dừng hệ thống
```bash
./scripts/stop.sh dev    # Dừng môi trường dev
./scripts/stop.sh prod   # Dừng môi trường prod
```
*Muốn xóa sạch dữ liệu database để làm lại từ đầu?*
```bash
./scripts/stop.sh dev --with-volumes
```

---

## Ví dụ kiểm thử API nhanh
Sau khi app đã chạy (`Started Main in ... seconds`), các ông có thể dùng `curl` để test:

### 1. Đăng ký tài khoản mới (Sign Up)
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
        "username": "new_user",
        "password": "SecurePassword123!",
        "email": "user@example.com"
      }'
```

### 2. Đăng nhập (Sign In)
```bash
curl -v -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
        "username": "new_user",
        "password": "SecurePassword123!"
      }'
```
*Lưu ý: Dùng `-v` để thấy server trả về Cookie `Authorization`.* hí.
*Tôi cực ký khuyến khích anh em học thêm về bash, khi mình làm chủ hệ thống rồi là mình có cái nhìn nó khác lắm.

---
**Mọi thứ đã sẵn sàng! Chúc các ông code vui vẻ thoai!**
