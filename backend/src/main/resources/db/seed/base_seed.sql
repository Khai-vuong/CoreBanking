-- Base seed for local development.
-- Password for every user: Password123!
-- The password is stored as a BCrypt hash, never as plain text.

BEGIN;

INSERT INTO customers (id, name, email, phone, location, customer_type)
VALUES
    (1, 'Nguyen Van A', 'nguyen.van.a@mock.corebanking.local', '0900000001', 'Ho Chi Minh city', 'PERSONAL'),
    (2, 'Le Van B', 'le.van.b@mock.corebanking.local', '0900000002', 'Ha Noi', 'VIP'),
    (3, 'Tran Chi C', 'tran.chi.c@mock.corebanking.local', '0900000003', 'Ho Chi Minh city', 'ORGANIZATION'),
    (4, 'Dich Vu 5G', 'dich.vu.5g@mock.corebanking.local', '0900000004', 'Ha Noi', 'ORGANIZATION');

INSERT INTO users (id, username, password_hash, customer_id, role, status)
VALUES
    (1, 'admin.mock', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', NULL, 'ADMIN', 'ACTIVE'),
    (2, 'nhan.vien', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', NULL, 'STAFF', 'ACTIVE'),
    (3, 'nguyen.van.a', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', 1, 'CUSTOMER', 'ACTIVE'),
    (4, 'le.van.b', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', 2, 'CUSTOMER', 'ACTIVE'),
    (5, 'tran.chi.c', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', 3, 'CUSTOMER', 'ACTIVE'),
    (6, 'dich.vu.5g', '$2a$10$0gQ6.qjjTkhsUMm5kXGmoeUEX6G0CQJgauWLeQXlHZDzq3JSTMPgq', 4, 'CUSTOMER', 'ACTIVE');

-- A has two accounts. The remaining customers have one account each.
INSERT INTO accounts (id, customer_id, balance, transaction_limit, status, tier)
VALUES
    (1, 1, 50000000.0000, 100000000.0000, 'ACTIVE', 'SILVER'),
    (2, 1, 10000000.0000, 100000000.0000, 'ACTIVE', 'SILVER'),
    (3, 2, 100000000.0000, 500000000.0000, 'ACTIVE', 'GOLD'),
    (4, 3, 500000000.0000, 1000000000.0000, 'ACTIVE', 'PLATINUM'),
    (5, 4, 2000000000.0000, 1000000000.0000, 'ACTIVE', 'DIAMOND');

SELECT setval(pg_get_serial_sequence('customers', 'id'), (SELECT MAX(id) FROM customers));
SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('accounts', 'id'), (SELECT MAX(id) FROM accounts));

COMMIT;
