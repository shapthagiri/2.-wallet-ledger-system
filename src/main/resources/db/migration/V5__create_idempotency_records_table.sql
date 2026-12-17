
CREATE TABLE idempotency_records (

                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                     user_id UUID NOT NULL,

                                     operation VARCHAR(30) NOT NULL,

                                     idempotency_key VARCHAR(255) NOT NULL,

                                     request_hash CHAR(64) NOT NULL,

                                     status VARCHAR(20) NOT NULL,

                                     response_status SMALLINT,

                                     response_body JSONB,

                                     created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT fk_idempotency_user
                                         FOREIGN KEY (user_id)
                                             REFERENCES app_users(id),

                                     CONSTRAINT uk_idempotency_scope
                                         UNIQUE (user_id, operation, idempotency_key),

                                     CONSTRAINT chk_idempotency_status
                                         CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),

                                     CONSTRAINT chk_idempotency_response
                                         CHECK (
                                             status != 'COMPLETED'
                                             OR (
                                             response_status IS NOT NULL
                                             AND response_body IS NOT NULL
                                             )
)
    );

CREATE INDEX idx_idempotency_created_at
    ON idempotency_records(created_at);
