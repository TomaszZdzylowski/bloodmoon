CREATE TABLE users
(
    id             UUID                     NOT NULL,
    email          VARCHAR(255)             NOT NULL,
    password       VARCHAR(255)             NOT NULL,
    first_name     VARCHAR(255),
    last_name      VARCHAR(255),
    status         VARCHAR(30)              NOT NULL,
    email_verified BOOLEAN                  NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);