
CREATE TABLE wallet_accounts (
                                 id UUID PRIMARY KEY,

                                 user_id UUID NOT NULL,

                                 balance NUMERIC(19, 2) NOT NULL DEFAULT 0.00,

                                 currency VARCHAR(3) NOT NULL DEFAULT 'INR',

                                 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT uk_wallet_accounts_user_id
                                     UNIQUE (user_id),

                                 CONSTRAINT fk_wallet_accounts_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES app_users(id),

                                 CONSTRAINT chk_wallet_accounts_balance
                                     CHECK (balance >= 0),

                                 CONSTRAINT chk_wallet_accounts_currency
                                     CHECK (currency = UPPER(currency)),

                                 CONSTRAINT chk_wallet_accounts_status
                                     CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
);
