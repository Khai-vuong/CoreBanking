CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(30),
    location VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    customer_type VARCHAR(30) NOT NULL DEFAULT 'PERSONAL',
    CONSTRAINT customers_type_valid CHECK (customer_type IN ('PERSONAL', 'ORGANIZATION', 'VIP'))
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    customer_id BIGINT UNIQUE REFERENCES customers(id),
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT users_role_valid CHECK (role IN ('CUSTOMER', 'STAFF', 'ADMIN')),
    CONSTRAINT users_status_valid CHECK (status IN ('ACTIVE', 'LOCKED', 'DISABLED'))
);

CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
    transaction_limit NUMERIC(19, 4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT accounts_balance_non_negative CHECK (balance >= 0),
    CONSTRAINT accounts_transaction_limit_positive CHECK (transaction_limit > 0),
    CONSTRAINT accounts_status_valid CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED'))
);

CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_type VARCHAR(30) NOT NULL,
    source_account_id BIGINT REFERENCES accounts(id),
    destination_account_id BIGINT REFERENCES accounts(id),
    amount NUMERIC(19, 4) NOT NULL,
    transaction_fee NUMERIC(19, 4) NOT NULL DEFAULT 0,
    transaction_location VARCHAR(255),
    transaction_time TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT transactions_amount_positive CHECK (amount > 0),
    CONSTRAINT transactions_fee_non_negative CHECK (transaction_fee >= 0),
    CONSTRAINT transactions_type_valid CHECK (transaction_type IN ('WITHDRAWAL', 'DEPOSIT', 'TRANSFER')),
    CONSTRAINT transactions_accounts_by_type_valid CHECK (
        (transaction_type = 'DEPOSIT' AND source_account_id IS NULL AND destination_account_id IS NOT NULL)
        OR (transaction_type = 'WITHDRAWAL' AND source_account_id IS NOT NULL AND destination_account_id IS NULL)
        OR (transaction_type = 'TRANSFER' AND source_account_id IS NOT NULL AND destination_account_id IS NOT NULL)
    ),
    CONSTRAINT transactions_different_accounts CHECK (
        source_account_id IS NULL OR destination_account_id IS NULL OR source_account_id <> destination_account_id
    )
);

CREATE TABLE alerts (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT NOT NULL REFERENCES transactions(id),
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT alerts_status_valid CHECK (status IN ('PENDING', 'RESOLVED'))
);

CREATE TABLE account_status_history (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts(id),
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    changed_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT account_status_history_old_status_valid CHECK (
        old_status IS NULL OR old_status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED')
    ),
    CONSTRAINT account_status_history_new_status_valid CHECK (
        new_status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED')
    )
);

CREATE INDEX idx_users_customer_id ON users(customer_id);
CREATE INDEX idx_accounts_customer_id ON accounts(customer_id);
CREATE INDEX idx_transactions_source_account_id ON transactions(source_account_id);
CREATE INDEX idx_transactions_destination_account_id ON transactions(destination_account_id);
CREATE INDEX idx_transactions_time ON transactions(transaction_time);
CREATE INDEX idx_alerts_transaction_id ON alerts(transaction_id);
CREATE INDEX idx_account_status_history_account_id ON account_status_history(account_id);
CREATE INDEX idx_account_status_history_changed_by ON account_status_history(changed_by);
