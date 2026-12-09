CREATE TABLE email_verification_tokens
(
    id         UUID                     NOT NULL,
    user_id    UUID                     NOT NULL,
    token VARCHAR(64)              NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at    TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_email_verification_tokens
        PRIMARY KEY (id),

    CONSTRAINT uk_email_verification_tokens
        UNIQUE (token),

    CONSTRAINT fk_email_verification_tokens_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_email_verification_tokens_user_id
    ON email_verification_tokens (user_id);