CREATE TABLE organizations(
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(254) NOT NULL,
    created_at TIMESTAMP NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_organizations_name UNIQUE (name)
);