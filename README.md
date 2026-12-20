# Core Banking Mock

Monorepo học tập để xây dựng một hệ thống ngân hàng mô phỏng, ưu tiên backend và phân tích dữ liệu trên mock data.

## Cấu trúc

```text
core-banking/
├── backend/       # Spring Boot 3.5 + Java 21 + PostgreSQL
├── frontend/      # React + Vite (sẽ mở rộng sau)
├── docker-compose.yml
├── AGENT.md       # Quy ước dành cho AI/code agent
└── skills.md      # Lộ trình kỹ năng và các workflow đề xuất
```

Backend dùng cấu trúc feature-first:

```text
backend/src/main/java/com/corebanking/
├── accounts/      # Account.java, AccountController.java, AccountService.java, AccountRepository.java, dtos/
├── transactions/  # Transaction.java, TransactionController.java, TransactionService.java, TransactionRepository.java, dtos/
├── customers/     # Customer.java, CustomerController.java, CustomerService.java, CustomerRepository.java, dtos/
├── users/          # User authentication/RBAC domain and dtos/
├── security/       # Transaction alert and fraud detection domain
├── fileexport/     # Account statement Excel/PDF exports
└── accountstatushistory/ # AccountStatusHistory audit domain and dtos/
```

## Yêu cầu

- JDK 21+
- Maven 3.6.3+
- Node.js 20+
- Docker Desktop (để chạy PostgreSQL)

## Chạy toàn bộ backend và PostgreSQL bằng Docker Compose

```bash
docker compose up --build
```

Compose khởi động PostgreSQL và backend; backend chỉ chạy sau khi database healthy. API có tại `http://localhost:8080`, health check tại `http://localhost:8080/actuator/health`. PostgreSQL được expose tại host port `5433` (container port `5432`) để tránh xung đột với PostgreSQL native.

Thông tin kết nối mặc định: database `core_banking`, user `banking_app`, password `banking_app`. Có thể override `POSTGRES_DB`, `DB_USERNAME` và `DB_PASSWORD` bằng biến môi trường hoặc file `.env` ở thư mục gốc. Dữ liệu PostgreSQL được giữ trong named volume `core-banking-postgres-data`.

Xem log bằng `docker compose logs -f backend`; dừng các container bằng `docker compose down`. Lệnh `docker compose down -v` cũng xóa dữ liệu database trong volume.

### Reset và seed toàn bộ dữ liệu mock

Để xóa database hiện tại, chạy lại Flyway migration và tạo toàn bộ mock data:

```powershell
.\scripts\reset-and-seed.ps1
```

Script sẽ yêu cầu nhập `RESET` để xác nhận thao tác xóa volume. Sau đó script chạy theo thứ tự: clear database, Flyway migration, `base_seed.sql` cho users/customers/accounts và `mock_transaction_seed.sql` cho transactions, alerts và scheduled payments.

## Chạy backend bằng Maven trên máy

```bash
mvn -f backend/pom.xml spring-boot:run
```

Khi chạy backend ngoài Docker, hãy khởi động PostgreSQL trước bằng `docker compose up -d postgres`. Flyway tự chạy các migration trong `backend/src/main/resources/db/migration` khi ứng dụng khởi động và lưu lịch sử trong bảng `flyway_schema_history`:

```sql
SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;
```

Tạo migration mới bằng file có dạng `V2__describe_change.sql`. Không sửa migration đã chạy; hãy tạo version mới.

## CRUD API

Các domain `customers`, `users`, `accounts`, `transactions` đều có:

- `POST /api/v1/{domain}`
- `GET /api/v1/{domain}/{id}`
- `GET /api/v1/{domain}?page=0&size=20&sort=id,asc`
- `PUT /api/v1/{domain}/{id}`
- `DELETE /api/v1/{domain}/{id}`

Request DTO nằm trong thư mục `dtos` của từng domain. Password trong `CreateUserDto`/`UpdateUserDto` hiện được đặt tên là `passwordHash`; cần tích hợp `PasswordEncoder` trước khi dùng đăng nhập thật.

## Transaction analysis API

Các endpoint phân tích giao dịch yêu cầu role `STAFF` hoặc `ADMIN` và chỉ tổng hợp giao dịch có `status = SUCCESS`:

- `GET /api/v1/analysis/transactions/weekly?fromDate=2026-01-01&toDate=2026-12-31`
- `GET /api/v1/analysis/transactions/quarterly?year=2026`
- `GET /api/v1/analysis/transactions/yearly`

Weekly chuẩn hóa kỳ theo thứ Hai, tương ứng với `date_trunc('week')` của PostgreSQL. `fromDate` và `toDate` không bắt buộc; nếu bỏ trống, hệ thống dùng tuần hiện tại. Quarterly trả đủ 4 quý của năm được chọn, mặc định là năm hiện tại. Yearly trả 5 năm gần nhất, bao gồm năm hiện tại.

Mỗi response gồm `totalVolume`, `maximumAmount`, `minimumAmount`, `averageAmount` và volume riêng cho `depositVolume`, `transferVolume`, `withdrawalVolume`. Kỳ không có giao dịch vẫn được trả về với các metric bằng `0`.

## Fraud alerts API

Các endpoint alert yêu cầu role `STAFF` hoặc `ADMIN`:

- `GET /api/v1/alerts?accountId=5&status=PENDING&page=0&size=20`
- `GET /api/v1/alerts/{id}`
- `PATCH /api/v1/alerts/{id}/resolve`

Alert được tạo sau khi transaction thành công nếu phát hiện một trong các heuristic: transaction lớn từ `100000000 VND` hoặc có từ 3 transaction nguồn thành công trong cùng cửa sổ 10 phút. Có thể cấu hình bằng `SECURITY_FRAUD_LARGE_TRANSACTION_THRESHOLD`, `SECURITY_FRAUD_VELOCITY_WINDOW_MINUTES` và `SECURITY_FRAUD_VELOCITY_COUNT_THRESHOLD`.

## File export và sao kê tài khoản

Endpoint yêu cầu đăng nhập và cho phép customer xuất sao kê account của chính mình; STAFF/ADMIN có thể xuất theo account được chọn:

```text
GET /api/v1/file-exports/statements?accountId=5&fromDate=2026-01-01&toDate=2026-12-31&format=EXCEL
GET /api/v1/file-exports/statements?accountId=5&fromDate=2026-01-01&toDate=2026-12-31&format=PDF
```

Với file lớn, có thể dùng chế độ async:

```text
POST /api/v1/file-exports/statements/async?accountId=5&fromDate=2026-01-01&toDate=2026-12-31&format=EXCEL
GET  /api/v1/file-exports/jobs/{jobId}
GET  /api/v1/file-exports/jobs/{jobId}/download
```

Job chuyển qua các trạng thái `PENDING`, `PROCESSING`, `COMPLETED` hoặc `FAILED`. Chỉ tải file khi job ở trạng thái `COMPLETED`.

Sao kê chỉ gồm transaction `SUCCESS`, phân loại debit cho transfer out/withdraw và credit cho transfer in/deposit. Transfer hiển thị tên customer gửi/nhận. File có hàng tổng debit, credit, phí và số dư cuối kỳ; file Excel có biểu đồ xu hướng Debit/Credit. Header sử dụng `Ngân hàng XYZ`, Excel dùng Arial và PDF dùng font Unicode DejaVu Sans (có thể override bằng `FILE_EXPORT_PDF_FONT_PATH`).

## Chạy backend

```bash
cd backend
mvn spring-boot:run
```

Kiểm tra: `GET http://localhost:8080/api/v1/health` và `GET http://localhost:8080/actuator/health`.

## Swagger UI

Swagger UI được cung cấp tại:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Trong Swagger UI, nhấn `Authorize`, nhập JWT theo dạng `Bearer <token>` hoặc chỉ nhập token tùy theo giao diện, sau đó có thể thử các API của `Users`. API user được mô tả gồm quyền STAFF/ADMIN cho CRUD và quyền authenticated cho `/users/me` và đổi mật khẩu.

## Chạy frontend

```bash
cd frontend
npm install
npm run dev
```

Đây là hệ thống mô phỏng phục vụ học tập, không dùng dữ liệu hoặc nghiệp vụ ngân hàng thật.
