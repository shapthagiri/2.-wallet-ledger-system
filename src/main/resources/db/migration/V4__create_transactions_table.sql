CREATE TABLE transactions(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    wallet_id UUID NOT NULL,

    type VARCHAR(20) NOT NULL,

    amount NUMERIC(19,2) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    description VARCHAR(255),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallet_accounts(id),

    CONSTRAINT chk_transaction_type
            CHECK(type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),

    CONSTRAINT chk_transaction_amount
        CHECK(amount > 0),

    CONSTRAINT chk_transaction_status
        CHECK(status IN ('PENDING', 'SUCCESS', 'FAILED'))
);

CREATE INDEX idx_transactions_wallet_id
     ON transactions(wallet_id);