ALTER TABLE idempotency_records
ALTER COLUMN response_status TYPE INTEGER
USING response_status::INTEGER;