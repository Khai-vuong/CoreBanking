ALTER TABLE transactions
    ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS';

ALTER TABLE transactions
    ADD CONSTRAINT transactions_status_valid
        CHECK (status IN ('SUCCESS', 'FAIL'));
