# Phân tích mô hình đe dọa (Threat Model - STRIDE)

Tài liệu này phân tích các nguy cơ bảo mật tiềm tàng dựa trên khung tham chiếu **STRIDE** tiêu chuẩn công nghiệp, giúp các ông hiểu rõ hệ thống được bảo vệ như thế nào.

---

## Ranh giới kiến trúc & Luồng dữ liệu

```
          [ Internet Công Cộng ]
                   │  (HTTP / HTTPS)
                   ▼
         [ Host Firewall / Reverse Proxy ]
                   │  (Forward port 8080)
                   ▼
  ======================= Ranh giới mạng ảo Docker =======================
  │                                                                      │
  │   [ app_service Container ] (Non-Root, Hardened JRE)                 │
  │                │                                                     │
  │                │  (Mạng nội bộ: Cô lập hoàn toàn)                     │
  │                ▼                                                     │
  │   [ app_database Container ] (PostgreSQL, Không mở port ra ngoài)    │
  │                                                                      │
  ========================================================================
```

---

## Ma trận STRIDE

| Đe dọa | Tác động | Vector tấn công | Cách phòng vệ | Rủi ro còn lại |
|---|---|---|---|---|
| **S**poofing (Giả mạo) | Chiếm quyền user | • Đánh cắp JWT token.<br>• Dò mật khẩu admin. | • JWT lưu trong Cookie **HttpOnly; SameSite=Strict; Secure**.<br>• Password hash bằng **BCrypt (Strength 12)**. | User đặt pass quá yếu. |
| **T**ampering (Sửa đổi) | Sửa code/dữ liệu trái phép | • Sửa SQL migration.<br>• Inject payload độc hại. | • Quản lý schema duy nhất qua **Flyway**.<br>• File backup được set quyền **600**. | Máy host bị chiếm quyền root. |
| **R**epudiation (Chối bỏ) | Không truy được vết hành động | • Xóa tài khoản, ban user không có log. | • Ghi log chi tiết ở tầng Use Case.<br>• Log được đẩy ra stdout/stderr để Docker quản lý. | Chưa có máy chủ lưu log tập trung bên ngoài. |
| **I**nformation Disclosure (Rò rỉ) | Lộ dữ liệu nhạy cảm | • SQL Injection.<br>• Lộ port DB 5432. | • Dùng tham số hóa (Parameterized queries) trong JDBC.<br>• **Cô lập mạng DB**, không expose port. | Lộ secret nếu bật log level DEBUG. |
| **D**enial of Service (DoS) | Làm sập hệ thống | • Log phình to đầy ổ cứng.<br>• Spam request làm tràn RAM. | • Docker **log-rotation** (max 10MB/file).<br>• Cấu hình **resource limits** (max 1GB RAM). | Tấn công DDoS quy mô lớn. |
| **E**levation of Privilege (Leo thang) | Chiếm quyền quản trị | • Chiếm container rồi breakout ra host.<br>• Lạm dụng docker.sock. | • Chạy bằng user **phi quản trị** (appuser).<br>• **CẤM** mount docker.sock. | Lỗi kernel (Dirty COW...). |

---

## Kế hoạch hành động cho rủi ro còn lại

1. **Chiếm quyền máy Host**: Đây là rủi ro cao nhất. Các ông phải dùng SSH Key, tắt pass login và cài Fail2Ban ngay lập tức.
2. **Tấn công DDoS**: Docker không thể chống được cái này. Các ông nên vứt app ra sau Cloudflare hoặc cấu hình Rate-limiting ở Nginx chẳn hạn hoặc có cách nào ngon thì chia sẻ tui với hí.
3. **Lộ Secret trong Log**: Tuyệt đối không in (print) raw request body vào log ở môi trường Production. Chỉ bật level `INFO` thay vì `DEBUG`.

---
**Hiểu rõ kẻ thù là cách tốt nhất để xây dựng một hệ thống bất khả xâm phạm.**