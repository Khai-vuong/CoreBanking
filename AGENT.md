# AI Agent Guide — Core Banking

## Mục tiêu

Xây dựng một core banking mô phỏng để học Spring Boot, thiết kế API, PostgreSQL, tạo mock data và phân tích dữ liệu. Đây không phải hệ thống tài chính production.

## Nguyên tắc

- Backend là phần ưu tiên; frontend chỉ mở rộng khi API và domain đã ổn định.
- Dùng Java 21, Spring Boot 3.5.x, Maven và PostgreSQL.
- Tách rõ controller, service, repository và domain. Mỗi bảng là một domain độc lập.
- Cấu trúc package bắt buộc là feature-first: `accounts`, `transactions`, `customers`.
- Mỗi domain tự chứa entity, controller, service, repository và `dtos`: `<domain>/Account.java`, `<domain>/AccountController.java`, `<domain>/AccountService.java`, `<domain>/AccountRepository.java`, `<domain>/dtos/`.
- Mọi thay đổi nghiệp vụ quan trọng cần có test; không dùng số dư hoặc giao dịch giả như dữ liệu thật.
- Không commit secrets. Dùng biến môi trường cho thông tin kết nối.
- Với các thay đổi liên quan số dư, tiền tệ hoặc giao dịch, phải kiểm tra tính chính xác, idempotency và transaction boundary.

## Quy trình mặc định

1. Đọc README và `skills.md` trước khi thay đổi kiến trúc.
2. Xác định acceptance criteria và tác động tới domain/API/database.
3. Implement thay đổi nhỏ, dễ review.
4. Chạy test/build phù hợp và ghi nhận giới hạn môi trường nếu không chạy được.
5. Cập nhật tài liệu API hoặc migration khi contract thay đổi.

## Quy ước code

- Package gốc: `com.corebanking`.
- Tên domain và field dùng tiếng Anh: `customers`, `accounts`, `transactions`, `users`, `alerts`, `accountstatushistory`.
- Tên class theo mẫu: `CustomerController`, `CustomerService`, `CustomerRepository`.
- Tên database table dùng snake_case và số nhiều: `customers`, `accounts`, `transactions`.
- Tên database column dùng snake_case và tiếng Anh: `transaction_limit`, `created_at`, `transaction_type`.
- Enum phải dùng `EnumType.STRING`, không lưu ordinal number. Các enum chuẩn gồm `TransactionType` (`WITHDRAWAL`, `DEPOSIT`, `TRANSFER`), `CustomerType` (`PERSONAL`, `ORGANIZATION`, `VIP`), `AccountStatus` (`ACTIVE`, `INACTIVE`, `LOCKED`, `CLOSED`), `UserRole` (`CUSTOMER`, `STAFF`, `ADMIN`), `UserStatus` (`ACTIVE`, `LOCKED`, `DISABLED`) và `AlertStatus` (`PENDING`, `RESOLVED`).
- `Account.transactionLimit` là hạn mức áp dụng thực tế; hạn mức có thể được khởi tạo dựa trên `CustomerType` trong service/policy, không lưu `transaction_limit` ở `customers`.
- Mọi thay đổi trạng thái account phải tạo bản ghi trong `account_status_history`.
- Không dùng tên viết sai như `Custommer`; tên domain chính xác là `Customer`.
- REST prefix: `/api/v1`.
- DTO không expose trực tiếp entity JPA.
- Entity, DTO và response object dùng Lombok `@Builder`; entity phải có `@NoArgsConstructor` để JPA khởi tạo.
- CRUD list dùng Spring `Pageable`; endpoint collection trả về `Page<T>`.
- Code phải ưu tiên readability: không viết method một dòng, mỗi method cách nhau một dòng trống, mỗi thuộc tính trong builder nằm trên một dòng, và method controller đặt ngay sau annotation mapping.
- Dùng `BigDecimal` cho tiền, không dùng `double`.
- Timestamps dùng UTC và kiểu Java time.
- Migration database đặt trong `backend/src/main/resources/db/migration`.
