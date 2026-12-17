UPDATE ledger_accounts
SET
    account_code = 'SYSTEM-CLEARING-INR',
    name = 'System Clearing Account - INR',
    account_type = 'ASSET'
WHERE account_code = 'SYSTEM-OPENING-EQUITY-INR';