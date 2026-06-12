# Cấu trúc dự án - Clean Architecture + DDD

## Tổ chức thư mục

Dưới đây là cách tôi phân chia "lãnh thổ" cho code để đảm bảo tính tường minh, dễ quản lý và sẵn sàng scale lớn hí.

```
src/main/java/com/springboot/
│
├── presentation/                    [LAYER 1: Presentation - Giao diện HTTP]
│   ├── controllers/                 # Nơi nhận request, trả response
│   │   └── AuthController.java
│   └── dtos/                        # DTO dùng riêng cho tầng presentation - nơi nhận request từ client đầy đủ đó.
│       └── auth/
│           ├── LoginRequest.java
│           └── AuthResponse.java
│
├── application/                     [LAYER 3: Application - Trái tim nghiệp vụ]
│   ├── services/                    # Facade/Adapter Pattern - Cầu nối
│   │   └── auth/
│   │       ├── AuthService.java 
│   │       └── impl/
│   │           └── AuthServiceImpl.java
│   │
│   └── usecases/                   ⭐ PRIMARY USE CASES - Tầng cực kỳ quan trọng
│       │
│       ├── auth/                   # Nghiệp vụ xác thực (Login, Register...)
│       │   ├── ValidateCredentialsUseCase.java        [Atomic - Đơn tử]
│       │   ├── GenerateAuthTokenUseCase.java          [Atomic]
│       │   ├── LoginUserUseCase.java                  [Orchestrator - Điều phối]
│       │   ├── impl/
│       │   │   ├── ValidateCredentialsUseCaseImpl.java
│       │   │   ├── GenerateAuthTokenUseCaseImpl.java
│       │   │   └── LoginUserUseCaseImpl.java
│       │   └── dto/
│       │       └── ... (Request/Response cho Use Cases) - có thắc mắc đoạn này thì tự hỏi AI đi hí.
│       │
│       └── user/                   # Nghiệp vụ quản lý User (Blacklist...)
│           ├── BlacklistUserUseCase.java      [Atomic]
│           └── ...
│
├── domain/                          [LAYER 4: Domain - Quy luật nghiệp vụ gốc]
│   ├── entities/                    # Entity chứa Business Logic gốc
│   │   └── User.java
│   └── repositories/                # Abstraction - Hợp đồng dữ liệu
│       ├── UserRepository.java
│
├── infrastructure/                  [LAYER 5: Infrastructure - Triển khai kỹ thuật]
│   ├── repositories/                # Thực thi JDBC, JPA cụ thể
│   │   └── UserRepositoryImpl.java
│   └── security/                    # JWT Provider, mã hóa...
│       └── JwtProvider.java
│
├── configurations/                  [LAYER 6: Configuration - Cấu hình hệ thống]
│   ├── exceptions/                  # Xử lý lỗi tập trung
│   │   ├── AppException.java
│   │   ├── ErrorCode.java
│   │   └── GlobalExceptionHandler.java
│   └── security/                    # Spring Security config
│
└── base/                            # Các thành phần dùng chung (Response envelope)
    └── response/
        ├── ApiResponse.java
        └── ...
```

---

## Chi tiết từng tầng (Tại sao làm vậy?)

### 1. Presentation Layer (HTTP/REST)
- **Vị trí**: `presentation/`
- **Trách nhiệm**: Chỉ làm việc với HTTP. Nhận JSON, validate format, và trả về ApiResponse.
- **Cấm**: Tuyệt đối không viết logic nghiệp vụ hay gọi trực tiếp Database ở đây.

### 2. Service Layer (Adapter/Facade)
- **Vị trí**: `application/services/`
- **Vai trò**: Là "người phiên dịch" giữa tầng Presentation và tầng Use Cases.
- **Nhiệm vụ**: Map DTO từ HTTP sang Use Case Request và ngược lại. Điều này giúp Use Case hoàn toàn "sạch", không quan tâm đến Web hay Mobile.

### 3. Application Layer (USE CASES) ⭐ KEY LAYER
Ở đây thì chỉ cần nhớ đơn giản mỗi hành động của người dùng là một **Use Case** thôi hí.
- **Atomic Use Case**: Xử lý một việc duy nhất (VD: Validate password, Tạo Token). Dễ test, dễ tái sử dụng.
- **Orchestrator Use Case**: Điều phối các Atomic Use Case để hoàn thành một workflow phức tạp (VD: Login = Validate + Generate Token).

### 4. Domain Layer (Trái tim của dự án)
- **Thực thể (User.java)**: Chứa logic cốt lõi. VD: Một user có quyền login hay không là do User Entity quyết định (`isLoginEnabled()`), không phải Service quyết định.
- **Quy tắc**: Tầng này không được phụ thuộc vào bất kỳ tầng nào khác.

### 5. Infrastructure Layer
- Nơi chứa các triển khai kỹ thuật cụ thể như SQL query (JDBC), gọi API bên thứ 3. Nếu sau này các ông muốn đổi từ JDBC sang JPA, chỉ cần sửa ở đây, logic nghiệp vụ không bị ảnh hưởng.

---

## Luồng dữ liệu (Data Flow)
Ví dụ luồng **Login**:
1. `AuthController`: Nhận request login.
2. `AuthService`: Chuyển data sang `LoginUserRequest`.
3. `LoginUserUseCase` (Orchestrator):
   - Gọi `ValidateCredentialsUseCase` (Atomic) để kiểm tra user/pass.
   - Gọi `GenerateAuthTokenUseCase` (Atomic) để lấy JWT.
4. `AuthService`: Nhận kết quả, trả về `AuthResponse`.
5. `AuthController`: Set cookie và trả JSON cho client.

---

## ✨ Lợi ích của cấu trúc này
- **Dễ Maintain**: Lỗi ở đâu sửa ở đó, không sợ "râu ông nọ cắm cằm bà kia" hí.
- **Dễ Test**: Các ông có thể viết Unit Test cho từng Use Case một cách cô lập.
- **Dễ Scale**: Muốn thêm tính năng mới (VD: Đăng ký, Quên mật khẩu)? Chỉ việc tạo thêm Use Case mới mà không cần đụng vào code cũ.

---
**Cấu trúc này cho phép các ông phát triển dự án ở cấp độ doanh nghiệp, ý là doanh nghiệp thường là nơi mà sự thay đổi là liên tục nhưng hệ thống vẫn luôn ổn định á.** 