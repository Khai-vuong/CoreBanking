ALTER TABLE accounts
    DROP CONSTRAINT accounts_status_valid;

ALTER TABLE accounts
    ADD CONSTRAINT accounts_status_valid
        CHECK (status IN ('PENDING', 'ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED'));

ALTER TABLE account_status_history
    DROP CONSTRAINT account_status_history_old_status_valid;

ALTER TABLE account_status_history
    ADD CONSTRAINT account_status_history_old_status_valid
        CHECK (
            old_status IS NULL
            OR old_status IN ('PENDING', 'ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED')
        );

ALTER TABLE account_status_history
    DROP CONSTRAINT account_status_history_new_status_valid;

ALTER TABLE account_status_history
    ADD CONSTRAINT account_status_history_new_status_valid
        CHECK (new_status IN ('PENDING', 'ACTIVE', 'INACTIVE', 'LOCKED', 'CLOSED'));
