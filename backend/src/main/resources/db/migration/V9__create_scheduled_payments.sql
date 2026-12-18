CREATE TABLE scheduled_payments (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    source_account_id BIGINT NOT NULL REFERENCES accounts(id),
    destination_account_id BIGINT NOT NULL REFERENCES accounts(id),
    amount NUMERIC(19, 4) NOT NULL,
    transaction_fee NUMERIC(19, 4) NOT NULL DEFAULT 0,
    transaction_location VARCHAR(255),
    cron_expression VARCHAR(100) NOT NULL,
    next_execution_at TIMESTAMPTZ,
    last_executed_at TIMESTAMPTZ,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    failure_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT scheduled_payments_amount_positive CHECK (amount > 0),
    CONSTRAINT scheduled_payments_fee_non_negative CHECK (transaction_fee >= 0),
    CONSTRAINT scheduled_payments_different_accounts
        CHECK (source_account_id <> destination_account_id),
    CONSTRAINT scheduled_payments_status_valid
        CHECK (status IN ('ACTIVE', 'PAUSED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX idx_scheduled_payments_due
    ON scheduled_payments (status, next_execution_at);
CREATE INDEX idx_scheduled_payments_customer_id
    ON scheduled_payments (customer_id);
