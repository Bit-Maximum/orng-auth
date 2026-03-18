CREATE TABLE IF NOT EXISTS credentials
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    hash       VARCHAR(255) NOT NULL,
    salt       VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_credentials_user_id
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE

);

CREATE INDEX IF NOT EXISTS idx_credentials_user_id ON credentials (user_id);
