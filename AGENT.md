# AI Agent Guide — Core Banking

## Mục tiêu

Xây dựng một core banking mô phỏng để học Spring Boot, thiết kế API, PostgreSQL, tạo mock data và phân tích dữ liệu. Đây không phải hệ thống tài chính production.

## Nguyên tắc

- Backend là phần ưu tiên; frontend chỉ mở rộng khi API và domain đã ổn định.
- Dùng Java 21, Spring Boot 3.5.x, Maven và PostgreSQL.
- Tách rõ controller, service, repository và domain. Mỗi bảng là một domain độc lập.
- Cấu trúc package bắt buộc là feature-first: `accounts`, `transactions`, `customers`.
- Domain xuất file dùng package `fileexport` và endpoint prefix `/api/v1/file-exports`.
- Mỗi domain tự chứa entity, controller, service, repository và `dtos`: `<domain>/Account.java`, `<domain>/AccountController.java`, `<domain>/AccountService.java`, `<domain>/AccountRepository.java`, `<domain>/dtos/`.
- Mọi thay đổi nghiệp vụ quan trọng cần có test; không dùng số dư hoặc giao dịch giả như dữ liệu thật.
- Không commit secrets. Dùng biến môi trường cho thông tin kết nối.
- Với các thay đổi liên quan số dư, tiền tệ hoặc giao dịch, phải kiểm tra tính chính xác, idempotency và transaction boundary.
- Tác vụ nặng như xuất file phải chạy async qua job có trạng thái; fraud detection chỉ được chạy sau khi transaction commit bằng transactional event listener.
- OpenAPI/Swagger dùng `springdoc-openapi`; không viết tài liệu endpoint thủ công nếu Spring có thể suy luận từ `@RestController`, mapping annotation, kiểu return và DTO.
- Mỗi domain có tài liệu OpenAPI phức tạp phải có file `<Domain>Swagger` riêng, ví dụ `UserSwagger` và `AuthSwagger`; file này chỉ chứa custom composed annotation (CCA) cho Swagger/OpenAPI.
- CCA được dùng cho `@Operation`, `@ApiResponses`, `@SecurityRequirement`, OpenAPI request body và `@ExampleObject`; không được gộp `@PreAuthorize`, `@Transactional` hoặc business/security runtime annotation vào CCA Swagger.
- Mỗi API quan trọng phải có description chi tiết, response chính và request body example copy/paste được trong Swagger UI.
- DTO request/response quan trọng phải có mô tả field bằng `@Schema`; validation annotation như `@NotBlank`, `@Size`, `@NotNull` phải phản ánh đúng contract API.
- API có request body mẫu phải dùng `@io.swagger.v3.oas.annotations.parameters.RequestBody` và `@ExampleObject` trong CCA của domain.
- Các response lỗi phổ biến (`400`, `401`, `403`, `404`, `409`) phải được mô tả nhất quán; CCA dùng chung có thể đặt trong package `shared.openapi`, còn CCA đặc thù đặt trong `<domain>Swagger`.
- Swagger/OpenAPI là metadata tĩnh của API, không lấy schema hoặc dữ liệu nghiệp vụ trực tiếp từ PostgreSQL. Swagger UI chỉ gọi API thật; API mới truy cập PostgreSQL/Redis theo logic runtime.
- Không đưa dữ liệu thật, secret, JWT thật hoặc thông tin nhạy cảm vào `@ExampleObject`; chỉ dùng mock data an toàn.
- Khi thêm endpoint hoặc DTO mới, phải cập nhật Swagger annotation ở cùng controller/DTO và README nếu endpoint dành cho người dùng bên ngoài.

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
- Enum phải dùng `EnumType.STRING`, không lưu ordinal number. Các enum chuẩn gồm `TransactionType` (`WITHDRAWAL`, `DEPOSIT`, `TRANSFER`), `CustomerType` (`PERSONAL`, `ORGANIZATION`, `VIP`), `AccountStatus` (`ACTIVE`, `INACTIVE`, `LOCKED`, `CLOSED`), `AccountTier` (`BASIC`, `SILVER`, `GOLD`, `PLATINUM`, `DIAMOND`), `UserRole` (`CUSTOMER`, `STAFF`, `ADMIN`), `UserStatus` (`ACTIVE`, `LOCKED`, `DISABLED`) và `AlertStatus` (`PENDING`, `RESOLVED`).
- Account tier được tính theo `balance` bằng VND: `BASIC < 10000000`, `SILVER >= 10000000 và < 100000000`, `GOLD >= 100000000 và < 500000000`, `PLATINUM >= 500000000 và < 2000000000`, `DIAMOND >= 2000000000`.
- `tier_at_transaction` lưu tier của tài khoản nguồn/tài khoản khởi tạo trước giao dịch. Sau giao dịch, phải cập nhật balance và tính lại tier cho mọi tài khoản liên quan, gồm cả người chuyển và người nhận nếu là chuyển khoản.
- `Account.transactionLimit` là hạn mức áp dụng thực tế; hạn mức có thể được khởi tạo dựa trên `CustomerType` trong service/policy, không lưu `transaction_limit` ở `customers`.
- Mọi thay đổi trạng thái account phải tạo bản ghi trong `account_status_history`.
- Không dùng tên viết sai như `Custommer`; tên domain chính xác là `Customer`.
- REST prefix: `/api/v1`.
- DTO không expose trực tiếp entity JPA.
- Entity, DTO và response object dùng Lombok `@Builder`; entity phải có `@NoArgsConstructor` để JPA khởi tạo.
- CRUD list dùng Spring `Pageable`; endpoint collection trả về `Page<T>`.
- Code phải ưu tiên readability: không viết method một dòng, mỗi method cách nhau một dòng trống, mỗi thuộc tính trong builder nằm trên một dòng, và method controller đặt ngay sau annotation mapping.
- Tên private method phải bắt đầu bằng dấu gạch dưới, ví dụ `_refreshTier`; giữ nguyên tên của public/protected method và constructor để không thay đổi API bên ngoài.
- Dùng `BigDecimal` cho tiền, không dùng `double`.
- File Excel/PDF có nội dung tiếng Việt phải dùng font Unicode hỗ trợ tiếng Việt; PDF ưu tiên OpenPDF và cần cấu hình font khi chạy Docker.
- Timestamps dùng UTC và kiểu Java time.
- Migration database đặt trong `backend/src/main/resources/db/migration`.
- Basic statistics là domain cross-domain, đặt trong package `basicstatistics` với `BasicStatisticController`, `BasicStatisticService` và DTOs riêng. Endpoint dùng prefix `/api/v1/basic-statistics`.
- Thống kê tier dùng `Account.tier` cho số account và `Transaction.tierAtTransaction` cho số transaction; thống kê location dùng `Customer.location`, location rỗng được chuẩn hóa thành `UNKNOWN`.
- Authentication đặt trong domain `auth`; password từ `/auth/register` phải được hash bằng BCrypt, không lưu plain text. JWT dùng HS256, secret và expiration đọc từ `JWT_SECRET` và `JWT_EXPIRATION_MS` trong environment/.env.
- `/api/v1/auth/register`, `/api/v1/auth/login`, `/api/v1/health` và `/actuator/health` là public; các API nghiệp vụ còn lại yêu cầu header `Authorization: Bearer <token>`.
- Phân quyền API dùng `@PreAuthorize`/method security. Basic statistics yêu cầu `STAFF` hoặc `ADMIN`; role `ADMIN` được xem là role quản trị toàn hệ thống và không bị giới hạn bởi rule dành cho các role khác.
- Role matrix cho CRUD hiện tại: `CUSTOMER` chưa được truy cập trực tiếp customers/accounts/transactions vì chưa có ownership check; `STAFF` được create/read/update customers, accounts và transactions; `ADMIN` được toàn quyền. Delete customer/account/transaction và update/delete transaction chỉ dành cho `ADMIN`.
## Testing standard

- Every business change must add or update tests in the same change. Cover normal input, empty optional parameters, missing required parameters, invalid formats, boundary values, not-found IDs, duplicate data, authentication, authorization and rollback behavior where applicable.
- Use JUnit 5 and AssertJ. Use Mockito for isolated service unit tests, MockMvc for controller/validation/security tests, and Testcontainers PostgreSQL/Redis for repository, migration, transaction and cache integration tests.
- Test names must describe the condition and expected result, for example `transfer_shouldReject_whenSourceBalanceIsInsufficient`.
- Pageable endpoints must test page zero, size one, empty page, out-of-range page, ascending/descending sort and invalid sort fields.
- Date-range endpoints must test valid ranges, equal dates, empty results, invalid format, missing required dates and `fromDate > toDate`.
- Auth and security tests must cover valid/wrong credentials, unknown users, missing/expired/invalid JWT, inactive users, unauthenticated access and insufficient roles.
- Customer and account tests must cover ownership, missing IDs, locked/closed accounts and cache eviction after customer changes.
- Transaction tests must cover balance arithmetic, fees, limits, insufficient funds, idempotency, concurrency and rollback. Analysis tests must cover period boundaries, empty periods, zero-volume filtering and all metrics. Export and async tests must cover content, filenames, formats, state transitions and failures.
- The initial domain test scope is Auth, Users, Customers and Accounts. New domains must follow this matrix before completion.

## Unit test strategy

- Unit tests prioritize business flows and high-value abnormal cases over CRUD completeness or line/branch coverage.
- Each important public service use case should have a successful business-flow test and a small number of meaningful rejection or boundary tests. Do not create a test for every possible branch when the behavior is already represented by a stronger flow test.
- Do not test private methods directly. Verify their behavior through the public service method that uses them.
- Do not duplicate controller validation, HTTP status, JWT filter or role-matrix tests in service unit tests. Those belong to MockMvc/security tests.
- Prefer checking business outcomes and important side effects: changed state, returned response, repository save/delete, cache eviction, audit history and encoded password.
- Simple CRUD methods need only a representative success test and a relevant not-found/empty case. Financial, ownership, security and state-transition flows require deeper tests because their failure can affect money or access control.
- A test suite is considered sufficient when it protects the important business flows and likely regressions, not when it tests every method or every line.
