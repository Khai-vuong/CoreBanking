# Skills roadmap

## Backend nền tảng

- Spring Boot fundamentals: configuration, profiles, dependency injection, REST và validation.
- Spring Data JPA: entity mapping, repository, transaction, pagination và query projection.
- PostgreSQL: schema design, indexing, constraints và Flyway migrations.
- Testing: JUnit 5, Mockito, Spring Boot Test và Testcontainers.

## Banking domain

- Customer, account, product, ledger transaction và beneficiary.
- Double-entry ledger ở mức mô phỏng.
- Idempotency key, optimistic locking và audit trail.
- Quy tắc số dư, pending/posted/reversed transaction và reconciliation.

## Data & analytics

- Seed dữ liệu có kiểm soát bằng profile `dev`.
- Tổng hợp giao dịch theo ngày/tháng, category và customer segment.
- Spring Data projections hoặc native SQL cho báo cáo.
- Kiểm tra chất lượng mock data trước khi phân tích.

## Frontend

- React + TypeScript, routing, query state và form validation.
- Dashboard số dư, giao dịch, biểu đồ và trạng thái lỗi API.
- Chỉ thêm UI sau khi API contract được xác định rõ.

## Workflow đề xuất

1. Chọn một use case nhỏ, ví dụ tạo account hoặc nạp tiền mock.
2. Viết domain rule và API contract.
3. Viết migration + test trước khi thêm seed data.
4. Implement service transactionally.
5. Thêm integration test và tài liệu endpoint.
6. Cập nhật dashboard/analytics nếu use case tạo ra dữ liệu mới.
