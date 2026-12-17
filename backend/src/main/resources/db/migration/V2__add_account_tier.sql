ALTER TABLE accounts
    ADD COLUMN tier VARCHAR(30) NOT NULL DEFAULT 'BASIC';

ALTER TABLE accounts
    ADD CONSTRAINT accounts_tier_valid
        CHECK (tier IN ('BASIC', 'SILVER', 'GOLD', 'PLATINUM', 'DIAMOND'));

ALTER TABLE transactions
    ADD COLUMN tier_at_transaction VARCHAR(30) NOT NULL DEFAULT 'BASIC';

ALTER TABLE transactions
    ADD CONSTRAINT transactions_tier_at_transaction_valid
        CHECK (tier_at_transaction IN ('BASIC', 'SILVER', 'GOLD', 'PLATINUM', 'DIAMOND'));
