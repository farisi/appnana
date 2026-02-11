CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users (
    id BIGINT PRIMARY KEY DEFAULT nextval ('users_seq'),
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(40),
    password VARCHAR(255) NOT NULL,
    password_expired_at DATE,
    group_id BIGINT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_users_group FOREIGN KEY (group_id) REFERENCES groups (id)
);

ALTER SEQUENCE users_seq OWNED BY users.id;

CREATE TABLE user_permission (
    user_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, permission_id),
    CONSTRAINT fk_userrole_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_userpermission_permision FOREIGN KEY (permission_id) REFERENCES permissions (id) ON DELETE CASCADE
);