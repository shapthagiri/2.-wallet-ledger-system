ALTER TABLE transactions
    ADD COLUMN transfer_reference UUID;

ALTER TABLE transactions
DROP CONSTRAINT chk_transaction_type;

ALTER TABLE transactions
    ADD CONSTRAINT chk_transaction_type
        CHECK (
            type IN (
                     'DEPOSIT',
                     'WITHDRAWAL',
                     'TRANSFER_OUT',
                     'TRANSFER_IN'
                )
            );

CREATE INDEX idx_transactions_transfer_reference
    ON transactions(transfer_reference);