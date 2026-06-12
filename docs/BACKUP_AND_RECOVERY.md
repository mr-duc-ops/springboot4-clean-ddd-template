# Chiến lược sao lưu và khôi phục (Backup & Disaster Recovery)

Data là tài sản quý giá nhất. Mất code thì gõ lại được, chứ mất database là "ăn cám". Tài liệu này hướng dẫn các ông cách bảo vệ và hồi sinh dữ liệu khi có sự cố.

---

## Chính sách sao lưu (Backup Policy)

Tôi đã thiết lập sẵn cơ chế tự động hóa để các ông yên tâm kê cao gối ngủ.

### 1. Tần suất và Lưu trữ
* **Thời điểm**: Backup chạy **hàng ngày** lúc `02:00 AM`.
* **Định dạng**: File SQL nén Gzip (`.sql.gz`) để tiết kiệm dung lượng.
* **Lưu giữ (Retention)**: Giữ lại trên đĩa trong **30 ngày**. Script sẽ tự động xóa các file cũ hơn để tránh đầy ổ cứng.
* **Lưu ý quan trọng**: Nên dùng `rclone` để đẩy thư mục `./backup` lên S3 hoặc Google Drive hàng tuần để đề phòng VPS sập vật lý.

### 2. Chạy backup bằng tay
Trước khi thực hiện các thay đổi lớn trên server, hãy chạy lệnh này để "mua bảo hiểm":
```bash
./scripts/backup.sh
```
* File backup sẽ nằm trong thư mục `./backup/`.

---

## Quy trình khôi phục (Disaster Recovery)

Nếu database bị lỗi hoặc các ông lỡ tay xóa nhầm data, hãy bình tĩnh làm theo các bước sau.

### Bước 1: Đảm bảo môi trường đang chạy
```bash
./scripts/start.sh prod
```

### Bước 2: Chạy script khôi phục
Script này cực kỳ thông minh, nó sẽ liệt kê danh sách các bản backup để các ông chọn:
```bash
./scripts/restore.sh
```

### Bước 3: Quy trình thực thi của script:
1. Quét thư mục `./backup` và hiện danh sách file (Mới nhất ở trên đầu).
2. Nhập số thứ tự tương ứng (VD: `0` cho bản mới nhất).
3. Xác nhận bằng cách gõ `yes`.
4. **Kill active connections**: Script sẽ tự động ngắt toàn bộ kết nối từ app đến database để giải phóng schema, tránh lỗi "database is being accessed by other users".
5. Giải nén và nạp lại dữ liệu vào Postgres.

---

## Xử lý khi Migration lỗi

Nếu các ông chạy `Flyway migration` mới mà bị lỗi schema:
1. Chạy `./scripts/backup.sh` ngay lập tức để giữ lại trạng thái lỗi (phục vụ điều tra).
2. Dùng `./scripts/restore.sh` để quay về bản backup gần nhất trước khi lỗi.
3. Sửa file migration ở máy local, test kỹ rồi mới deploy lại.

---

## Các kịch bản thảm họa thường gặp

| Sự cố | Chẩn đoán | Hành động khắc phục ngay |
|---|---|---|
| **Đầy ổ cứng Host** | Không ghi được file, container crash liên tục. | 1. Chạy `./scripts/cleanup.sh` để dọn rác Docker.<br>2. Xóa bớt các bản backup quá cũ. |
| **Lỗi file DB** | Log Postgres báo lỗi corruption hoặc không start được. | 1. Dừng sạch: `./scripts/stop.sh prod --with-volumes`.<br>2. Khởi động lại để tạo volume mới: `./scripts/start.sh prod`.<br>3. Khôi phục data: `./scripts/restore.sh`. |
| **VPS bị hack** | Có dấu hiệu bị chiếm quyền điều khiển. | 1. Ngắt mạng VPS ngay lập tức.<br>2. Export thư mục `./backup` sang máy sạch.<br>3. Cài lại VPS mới, hardening kỹ và restore lại data. |

---
**Backup không bao giờ là thừa. Hãy kiểm tra file backup định kỳ nhé các ông!**
