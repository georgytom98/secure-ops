CREATE TABLE app_users(
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    created_at TIMESTAMP NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_app_users_email UNIQUE (email)
);