CREATE SEQUENCE permissions_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE permissions (
    id BIGINT PRIMARY KEY DEFAULT nextval ('permissions_seq'),
    permission VARCHAR(100) UNIQUE NOT NULL,
    display_name VARCHAR(150),
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6)
);

ALTER SEQUENCE permissions_seq OWNED BY permissions.id;