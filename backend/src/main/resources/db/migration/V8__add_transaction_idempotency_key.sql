ALTER TABLE transactions
    ADD COLUMN idempotency_key VARCHAR(100);

UPDATE transactions
SET idempotency_key = 'legacy-transaction-' || id
WHERE idempotency_key IS NULL;

ALTER TABLE transactions
    ALTER COLUMN idempotency_key SET NOT NULL;

ALTER TABLE transactions
    ADD CONSTRAINT transactions_idempotency_key_unique UNIQUE (idempotency_key);
