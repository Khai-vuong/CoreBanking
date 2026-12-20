-- Transaction seed for local development.
-- Account mapping: A/TK1=1, A/TK2=2, B=3, C=4, Dich Vu 5G=5.

BEGIN;

DO $$
BEGIN
    IF (SELECT COUNT(*) FROM accounts) < 5 THEN
        RAISE EXCEPTION 'Run base_seed.sql before mock_transaction_seed.sql';
    END IF;
END
$$;

CREATE TEMP TABLE seeded_transactions (
    transaction_type VARCHAR(30) NOT NULL,
    source_account_id BIGINT,
    destination_account_id BIGINT,
    amount NUMERIC(19, 4) NOT NULL,
    transaction_fee NUMERIC(19, 4) NOT NULL,
    transaction_location VARCHAR(255),
    transaction_time TIMESTAMPTZ NOT NULL,
    tier_at_transaction VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    failure_reason VARCHAR(500),
    idempotency_key VARCHAR(100) NOT NULL
) ON COMMIT DROP;

-- C deposits monthly from June to December 2025 and 2026.
INSERT INTO seeded_transactions
SELECT
    'DEPOSIT', NULL, 4, amount * 1000000, 0,
    'Mock deposit',
    (month_start::date + TIME '09:00:00') AT TIME ZONE 'UTC',
    'PLATINUM', 'SUCCESS', NULL,
    'seed-c-deposit-' || TO_CHAR(month_start, 'YYYY-MM-DD')
FROM (
    SELECT month_start, amount
    FROM unnest(
        ARRAY[
            DATE '2025-06-05', DATE '2025-07-05', DATE '2025-08-05', DATE '2025-09-05',
            DATE '2025-10-05', DATE '2025-11-05', DATE '2025-12-05'
        ],
        ARRAY[810, 1640, 323, 409, 1338, 1181, 1720]
    ) AS deposit(month_start, amount)
    UNION ALL
    SELECT month_start, amount
    FROM unnest(
        ARRAY[
            DATE '2026-06-05', DATE '2026-07-05', DATE '2026-08-05', DATE '2026-09-05',
            DATE '2026-10-05', DATE '2026-11-05', DATE '2026-12-05'
        ],
        ARRAY[1739, 1882, 1146, 1204, 303, 892, 1237]
    ) AS deposit(month_start, amount)
) deposits;

-- Every Monday in 2025: C transfers to A/TK1, followed by an 8-million withdrawal.
INSERT INTO seeded_transactions
SELECT
    'TRANSFER', 4, 1, 10000000, 0, 'Mock weekly transfer',
    (monday + TIME '10:00:00') AT TIME ZONE 'UTC', 'PLATINUM', 'SUCCESS', NULL,
    'seed-c-a-tk1-transfer-' || TO_CHAR(monday, 'YYYY-MM-DD')
FROM generate_series(DATE '2025-06-01', DATE '2025-12-31', INTERVAL '1 day') AS days(monday)
WHERE EXTRACT(ISODOW FROM monday) = 1;

INSERT INTO seeded_transactions
SELECT
    'WITHDRAWAL', 1, NULL, 8000000, 0, 'Mock weekly withdrawal',
    (monday + INTERVAL '1 day' + TIME '10:00:00') AT TIME ZONE 'UTC', 'SILVER', 'SUCCESS', NULL,
    'seed-a-tk1-withdrawal-' || TO_CHAR(monday, 'YYYY-MM-DD')
FROM generate_series(DATE '2025-06-01', DATE '2025-12-31', INTERVAL '1 day') AS days(monday)
WHERE EXTRACT(ISODOW FROM monday) = 1;

-- Every Monday in 2026: C transfers to A/TK2, followed by an 8-million withdrawal.
INSERT INTO seeded_transactions
SELECT
    'TRANSFER', 4, 2, 10000000, 0, 'Mock weekly transfer',
    (monday + TIME '10:00:00') AT TIME ZONE 'UTC', 'PLATINUM', 'SUCCESS', NULL,
    'seed-c-a-tk2-transfer-' || TO_CHAR(monday, 'YYYY-MM-DD')
FROM generate_series(DATE '2026-06-01', DATE '2026-12-31', INTERVAL '1 day') AS days(monday)
WHERE EXTRACT(ISODOW FROM monday) = 1;

INSERT INTO seeded_transactions
SELECT
    'WITHDRAWAL', 2, NULL, 8000000, 0, 'Mock weekly withdrawal',
    (monday + INTERVAL '1 day' + TIME '10:00:00') AT TIME ZONE 'UTC', 'SILVER', 'SUCCESS', NULL,
    'seed-a-tk2-withdrawal-' || TO_CHAR(monday, 'YYYY-MM-DD')
FROM generate_series(DATE '2026-06-01', DATE '2026-12-31', INTERVAL '1 day') AS days(monday)
WHERE EXTRACT(ISODOW FROM monday) = 1;

-- Ten withdrawals in under three minutes. The tenth transaction creates an alert.
INSERT INTO seeded_transactions
SELECT
    'WITHDRAWAL', 1, NULL, 10000000, 0, 'Scam Center',
    TIMESTAMPTZ '2025-12-25 10:00:00+00' + (sequence_number - 1) * INTERVAL '15 seconds',
    'SILVER', 'SUCCESS', NULL,
    'seed-scam-center-withdrawal-' || sequence_number
FROM generate_series(1, 10) AS withdrawals(sequence_number);

-- Failed transfers followed by successful retries five minutes later.
INSERT INTO seeded_transactions
VALUES
    ('TRANSFER', 3, 2, 2000000, 0, 'Mock retry', TIMESTAMPTZ '2026-07-10 10:00:00+00', 'GOLD', 'FAIL', 'Insufficient funds in mock scenario', 'seed-b-a2-fail-2026-07-10'),
    ('TRANSFER', 3, 2, 2000000, 0, 'Mock retry', TIMESTAMPTZ '2026-07-10 10:05:00+00', 'GOLD', 'SUCCESS', NULL, 'seed-b-a2-success-2026-07-10'),
    ('TRANSFER', 3, 4, 3000000, 0, 'Mock retry', TIMESTAMPTZ '2026-08-15 14:00:00+00', 'GOLD', 'FAIL', 'Temporary processing failure', 'seed-b-c-fail-2026-08-15'),
    ('TRANSFER', 3, 4, 3000000, 0, 'Mock retry', TIMESTAMPTZ '2026-08-15 14:05:00+00', 'GOLD', 'SUCCESS', NULL, 'seed-b-c-success-2026-08-15');

INSERT INTO transactions (
    transaction_type, source_account_id, destination_account_id, amount,
    transaction_fee, transaction_location, transaction_time, tier_at_transaction,
    status, failure_reason, idempotency_key
)
SELECT
    transaction_type, source_account_id, destination_account_id, amount,
    transaction_fee, transaction_location, transaction_time, tier_at_transaction,
    status, failure_reason, idempotency_key
FROM seeded_transactions
ON CONFLICT (idempotency_key) DO NOTHING;

-- Only successful transactions affect balances.
UPDATE accounts AS account
SET balance = account.balance
    + COALESCE((
        SELECT SUM(seed.amount)
        FROM seeded_transactions AS seed
        WHERE seed.status = 'SUCCESS'
          AND seed.destination_account_id = account.id
    ), 0)
    - COALESCE((
        SELECT SUM(seed.amount + seed.transaction_fee)
        FROM seeded_transactions AS seed
        WHERE seed.status = 'SUCCESS'
          AND seed.source_account_id = account.id
    ), 0);

-- Fraud alert and account lock created by the tenth Scam Center withdrawal.
INSERT INTO alerts (transaction_id, reason, status)
SELECT transaction_id, 'HIGH_VELOCITY: 10 withdrawals within 3 minutes at Scam Center', 'PENDING'
FROM (
    SELECT id AS transaction_id
    FROM transactions
    WHERE idempotency_key = 'seed-scam-center-withdrawal-10'
) suspicious
WHERE NOT EXISTS (
    SELECT 1 FROM alerts WHERE alerts.transaction_id = suspicious.transaction_id
);

INSERT INTO account_status_history (account_id, old_status, new_status, reason, changed_by)
SELECT 1, 'ACTIVE', 'LOCKED', 'Automatic fraud lock after high-velocity withdrawals', 1
WHERE NOT EXISTS (
    SELECT 1
    FROM account_status_history
    WHERE account_id = 1
      AND reason = 'Automatic fraud lock after high-velocity withdrawals'
);

UPDATE accounts
SET status = 'LOCKED'
WHERE id = 1;

-- B schedules a monthly 100,000 VND transfer to Dich Vu 5G from October 2026.
INSERT INTO scheduled_payments (
    customer_id, source_account_id, destination_account_id, amount,
    transaction_fee, transaction_location, cron_expression, next_execution_at, status
)
SELECT 2, 3, 5, 100000, 0, 'Mock monthly scheduling', '0 0 1 * *',
       TIMESTAMPTZ '2026-10-01 00:00:00+00', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1
    FROM scheduled_payments
    WHERE customer_id = 2
      AND source_account_id = 3
      AND destination_account_id = 5
      AND cron_expression = '0 0 1 * *'
);

COMMIT;
