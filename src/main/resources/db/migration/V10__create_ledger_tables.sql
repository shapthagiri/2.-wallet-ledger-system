CREATE TABLE ledger_accounts (
                                 id UUID PRIMARY KEY,

                                 account_code VARCHAR(50) NOT NULL UNIQUE,

                                 name VARCHAR(100) NOT NULL,

                                 account_type VARCHAR(20) NOT NULL,

                                 currency VARCHAR(3) NOT NULL,

                                 wallet_id UUID UNIQUE,

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_ledger_accounts_wallet
                                     FOREIGN KEY (wallet_id)
                                         REFERENCES wallet_accounts(id),

                                 CONSTRAINT chk_ledger_account_type
                                     CHECK (account_type IN ('ASSET', 'LIABILITY', 'EQUITY')),

                                 CONSTRAINT chk_ledger_account_currency
                                     CHECK (currency = UPPER(currency))
);

CREATE TABLE ledger_journals (
                                 id UUID PRIMARY KEY,

                                 transaction_id UUID UNIQUE,

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_ledger_journals_transaction
                                     FOREIGN KEY (transaction_id)
                                         REFERENCES transactions(id)
);

CREATE TABLE ledger_entries (
                                id UUID PRIMARY KEY,

                                journal_id UUID NOT NULL,

                                ledger_account_id UUID NOT NULL,

                                entry_side VARCHAR(10) NOT NULL,

                                amount NUMERIC(19, 2) NOT NULL,

                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_ledger_entries_journal
                                    FOREIGN KEY (journal_id)
                                        REFERENCES ledger_journals(id),

                                CONSTRAINT fk_ledger_entries_account
                                    FOREIGN KEY (ledger_account_id)
                                        REFERENCES ledger_accounts(id),

                                CONSTRAINT chk_ledger_entry_side
                                    CHECK (entry_side IN ('DEBIT', 'CREDIT')),

                                CONSTRAINT chk_ledger_entry_amount
                                    CHECK (amount > 0)
);

CREATE INDEX idx_ledger_entries_journal_id
    ON ledger_entries(journal_id);

CREATE INDEX idx_ledger_entries_account_id
    ON ledger_entries(ledger_account_id);

INSERT INTO ledger_accounts (
    id,
    account_code,
    name,
    account_type,
    currency,
    wallet_id,
    created_at
)
SELECT
    gen_random_uuid(),
    'WALLET-' || wa.id::TEXT,
    'Wallet Liability - ' || wa.id::TEXT,
    'LIABILITY',
    wa.currency,
    wa.id,
    CURRENT_TIMESTAMP
FROM wallet_accounts wa;

INSERT INTO ledger_accounts (
    id,
    account_code,
    name,
    account_type,
    currency,
    wallet_id,
    created_at
)
VALUES (
           gen_random_uuid(),
           'SYSTEM-OPENING-EQUITY-INR',
           'System Opening Balance Equity - INR',
           'EQUITY',
           'INR',
           NULL,
           CURRENT_TIMESTAMP
       );

WITH totals AS (
    SELECT COALESCE(SUM(balance), 0)::NUMERIC(19, 2) AS total
    FROM wallet_accounts
),
     opening_journal AS (
INSERT INTO ledger_journals (
    id,
    transaction_id,
    created_at
)
SELECT
    gen_random_uuid(),
    NULL,
    CURRENT_TIMESTAMP
FROM totals
WHERE total > 0
    RETURNING id
),
opening_entries AS (
INSERT INTO ledger_entries (
    id,
    journal_id,
    ledger_account_id,
    entry_side,
    amount,
    created_at
)
SELECT
    gen_random_uuid(),
    oj.id,
    la.id,
    'DEBIT',
    t.total,
    CURRENT_TIMESTAMP
FROM opening_journal oj
    CROSS JOIN totals t
    JOIN ledger_accounts la
ON la.account_code = 'SYSTEM-OPENING-EQUITY-INR'

UNION ALL

SELECT
    gen_random_uuid(),
    oj.id,
    la.id,
    'CREDIT',
    wa.balance,
    CURRENT_TIMESTAMP
FROM opening_journal oj
    JOIN wallet_accounts wa
ON wa.balance > 0
    JOIN ledger_accounts la
    ON la.wallet_id = wa.id

    RETURNING id
    )
SELECT COUNT(*) FROM opening_entries;