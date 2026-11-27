CREATE TABLE app_users(
       id UUID PRIMARY KEY,
       email VARCHAR(255) NOT NULL,
       password_hash VARCHAR(255) NOT NULL,

       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

       CONSTRAINT uk_app_users_email UNIQUE (email),
       CONSTRAINT chk_app_users_email_lowercase
           CHECK (email = LOWER(email))
);