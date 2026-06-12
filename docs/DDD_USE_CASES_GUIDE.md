# Hướng dẫn thiết kế Use Case theo chuẩn DDD

Chào các ông, đây là phần "xương máu" nhất của dự án. Thay vì viết code bừa bãi trong Service, tôi tổ chức theo mô hình **Use Case** để đảm bảo code cực kỳ sạch, dễ test và dễ mở rộng.

---

## Tại sao không dùng Service truyền thống?
Trong các dự án Spring Boot thông thường, các ông hay nhồi nhét mọi thứ vào `AuthService`. Hậu quả là:
- File Service dài hàng nghìn dòng.
- Các phương thức phụ thuộc lẫn nhau, sửa chỗ này hỏng chỗ kia.
- Khó viết Unit Test vì phải mock quá nhiều thứ.

**Giải pháp của tôi**: Chia nhỏ mỗi hành động của người dùng thành một **Use Case** độc lập.

---

## Phân loại Use Case

Tôi chia thành 2 loại chính:

### 1. Atomic Use Case (Đơn tử)
Xử lý một logic nghiệp vụ duy nhất, không thể chia nhỏ hơn.
- Ví dụ: `ValidateCredentialsUseCase` chỉ làm đúng việc kiểm tra username/password và trạng thái tài khoản.
- Lợi ích: Có thể tái sử dụng ở nhiều nơi khác nhau.

### 2. Orchestrator Use Case (Điều phối)
Không chứa logic nghiệp vụ trực tiếp, mà đóng vai trò "nhạc trưởng" điều phối các Atomic Use Case.
- Ví dụ: `LoginUserUseCase` sẽ gọi:
  1. `ValidateCredentialsUseCase` (Để check pass).
  2. `GenerateAuthTokenUseCase` (Để tạo JWT).
- Kết hợp kết quả và trả về cho Service.

---

## Quy trình triển khai một tính năng mới

Khi các ông muốn thêm một tính năng (VD: "Khóa tài khoản"), hãy làm theo các bước:

1. **Định nghĩa Interface**: Nằm trong `application/usecases/`.
   ```java
   public interface LockUserUseCase {
       LockUserResponse execute(LockUserRequest request);
   }
   ```
2. **Tạo DTO**: Dùng Java `record` cho nó hiện đại và bất biến (Immutable).
3. **Triển khai Logic (Impl)**: Nằm trong package `impl/`. Nhớ dùng `@Component` để Spring quản lý.
4. **Viết Unit Test**: Đây là bắt buộc. Mỗi Use Case phải có ít nhất 3-5 test case (Happy path + Edge cases).

---

## Triết lý "Domain logic belongs to Domain"
Một quy tắc là: **Nghiệp vụ phải nằm ở Entity**.
- Đừng viết: `if (user.getStatus() == ACTIVE)` trong Use Case.
- Hãy viết: `if (user.isLoginEnabled())` và để logic đó trong file `User.java`.
Điều này giúp Entity của các ông thực sự có "linh hồn" (Rich Domain Model) thay vì chỉ là các class chứa data (Anemic Domain Model).

---
**Code theo cách này lúc đầu hơi mất công tí, nhưng về sau hệ thống phình to ra các ông sẽ thấy nó đáng giá như thế nào!** 
