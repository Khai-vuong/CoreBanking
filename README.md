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
├── alerts/         # Transaction alert domain and dtos/
└── accountstatushistory/ # AccountStatusHistory audit domain and dtos/
```

## Yêu cầu

- JDK 21+
- Maven 3.6.3+
- Node.js 20+
- Docker Desktop (để chạy PostgreSQL)

## Chạy PostgreSQL

```bash
docker compose up -d postgres
```

Thông tin mặc định: database `core_banking`, user `banking_app`, password `banking_app`, port `5432`.

## Database migration với Flyway

File `.env` đã được tạo với các trường kết nối để trống. Điền thông tin kết nối rồi chạy backend. Flyway sẽ tự động chạy các migration trong `backend/src/main/resources/db/migration` khi ứng dụng khởi động.

Hoặc chạy migration bằng Maven/Flyway CLI sau khi PostgreSQL đã sẵn sàng:

```bash
cd backend
mvn spring-boot:run
```

Lệnh trên sẽ kết nối tới physical PostgreSQL database và chạy migration pending. Flyway tạo bảng lịch sử `flyway_schema_history`; có thể kiểm tra các migration đã chạy bằng SQL:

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

## Chạy backend

```bash
cd backend
mvn spring-boot:run
```

Kiểm tra: `GET http://localhost:8080/api/v1/health` và `GET http://localhost:8080/actuator/health`.

## Chạy frontend

```bash
cd frontend
npm install
npm run dev
```

Đây là hệ thống mô phỏng phục vụ học tập, không dùng dữ liệu hoặc nghiệp vụ ngân hàng thật.
