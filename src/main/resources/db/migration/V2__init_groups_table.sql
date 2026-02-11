CREATE SEQUENCE groups_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE groups (
    id INTEGER PRIMARY KEY DEFAULT nextval ('groups_seq'),
    name VARCHAR(100) UNIQUE NOT NULL,
    display_name VARCHAR(150),
    description TEXT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6)
);

-- Kaitkan sequence dengan kolom id
ALTER SEQUENCE groups_seq OWNED BY groups.id;

CREATE TABLE group_permission (
    group_id INTEGER NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, permission_id),
    CONSTRAINT fk_userrole_user FOREIGN KEY (group_id) REFERENCES groups (id) ON DELETE CASCADE,
    CONSTRAINT fk_userrole_role FOREIGN KEY (permission_id) REFERENCES permissions (id) ON DELETE CASCADE
);