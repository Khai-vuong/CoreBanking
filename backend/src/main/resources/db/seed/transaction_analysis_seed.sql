-- Seed giao dịch phục vụ transaction analysis.
-- File này chạy thủ công, không được Flyway tự động thực thi.
--
-- Account mapping:
--   Nguyen Van A / TK1 -> accounts.id = 1
--   Le Van B     -> accounts.id = 3
--   Tran Chi C   -> accounts.id = 4
--
-- Seed này có thể chạy lại an toàn nhờ idempotency_key.

-- Get-Content .\backend\src\main\resources\db\seed\transaction_analysis_seed.sql -Raw | docker compose exec -T postgres psql -U banking_app -d core_banking

BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM accounts WHERE id = 1)
            OR NOT EXISTS (SELECT 1 FROM accounts WHERE id = 4)
            OR NOT EXISTS (SELECT 1 FROM accounts WHERE id = 3) THEN
        RAISE EXCEPTION 'Expected accounts 1, 3 and 4 do not exist';
    END IF;
END
$$;

CREATE TEMP
TABLE seeded_transactions (
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT NOT NULL,
    amount NUMERIC(19, 4) NOT NULL
) ON
COMMIT
DROP;

WITH inserted AS (
    INSERT INTO transactions (
        transaction_type,
        source_account_id,
        destination_account_id,
        amount,
        transaction_fee,
        transaction_location,
        transaction_time,
        tier_at_transaction,
        status,
        idempotency_key
    )
    SELECT
        'TRANSFER',
        1,
        3,
        100000.0000,
        0.0000,
        'SEED_ANALYSIS',
        (monday::date + TIME '12:00:00') AT TIME ZONE 'UTC',
        'SILVER',
        'SUCCESS',
        'seed-analysis-a-b-' || TO_CHAR(monday, 'YYYY-MM-DD')
    FROM generate_series(
        DATE '2026-05-18',
        DATE '2026-12-14',
        INTERVAL '1 week'
    ) AS series(monday)
    ON CONFLICT (idempotency_key) DO NOTHING
    RETURNING source_account_id, destination_account_id, amount
)
INSERT INTO seeded_transactions (
    source_account_id,
    destination_account_id,
    amount
)
SELECT source_account_id, destination_account_id, amount
FROM inserted;

WITH inserted AS (
    INSERT INTO transactions (
        transaction_type,
        source_account_id,
        destination_account_id,
        amount,
        transaction_fee,
        transaction_location,
        transaction_time,
        tier_at_transaction,
        status,
        idempotency_key
    )
    SELECT
        'TRANSFER',
        1,
        4,
        90000.0000,
        0.0000,
        'SEED_ANALYSIS',
        (monday::date + TIME '12:00:00') AT TIME ZONE 'UTC',
        'SILVER',
        'SUCCESS',
        'seed-analysis-a-c-' || TO_CHAR(monday, 'YYYY-MM-DD')
    FROM generate_series(
        DATE '2025-10-06',
        DATE '2025-12-29',
        INTERVAL '1 week'
    ) AS series(monday)
    ON CONFLICT (idempotency_key) DO NOTHING
    RETURNING source_account_id, destination_account_id, amount
)
INSERT INTO seeded_transactions (
    source_account_id,
    destination_account_id,
    amount
)
SELECT source_account_id, destination_account_id, amount
FROM inserted;

UPDATE accounts AS account
SET
    balance = account.balance - CASE
        WHEN account.id = 1 THEN COALESCE(
            (
                SELECT SUM(seed.amount)
                FROM seeded_transactions AS seed
                WHERE
                    seed.source_account_id = account.id
            ),
            0
        )
        ELSE 0
    END + CASE
        WHEN account.id IN (3, 4) THEN COALESCE(
            (
                SELECT SUM(seed.amount)
                FROM seeded_transactions AS seed
                WHERE
                    seed.destination_account_id = account.id
            ),
            0
        )
        ELSE 0
    END
WHERE
        account.id IN (1, 3, 4);

COMMIT;
