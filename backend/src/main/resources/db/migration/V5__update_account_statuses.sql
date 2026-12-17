-- Preserve existing data while replacing the old INACTIVE status with DORMANT.
UPDATE accounts
SET status = 'DORMANT'
WHERE status = 'INACTIVE';

UPDATE account_status_history
SET old_status = 'DORMANT'
WHERE old_status = 'INACTIVE';

UPDATE account_status_history
SET new_status = 'DORMANT'
WHERE new_status = 'INACTIVE';

ALTER TABLE accounts
    DROP CONSTRAINT accounts_status_valid;

ALTER TABLE accounts
    ADD CONSTRAINT accounts_status_valid
        CHECK (status IN ('ACTIVE', 'PENDING', 'DORMANT', 'FROZEN', 'LOCKED', 'CLOSED'));

ALTER TABLE account_status_history
    DROP CONSTRAINT account_status_history_old_status_valid;

ALTER TABLE account_status_history
    ADD CONSTRAINT account_status_history_old_status_valid
        CHECK (
            old_status IS NULL
            OR old_status IN ('ACTIVE', 'PENDING', 'DORMANT', 'FROZEN', 'LOCKED', 'CLOSED')
        );

ALTER TABLE account_status_history
    DROP CONSTRAINT account_status_history_new_status_valid;

ALTER TABLE account_status_history
    ADD CONSTRAINT account_status_history_new_status_valid
        CHECK (new_status IN ('ACTIVE', 'PENDING', 'DORMANT', 'FROZEN', 'LOCKED', 'CLOSED'));
