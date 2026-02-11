create SEQUENCE departments_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE departments (
    id INTEGER PRIMARY KEY DEFAULT nextval ('departments_seq'),
    name VARCHAR(40) UNIQUE NOT NULL,
    description TEXT,
    head_employee_id BIGINT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6)
);

ALTER SEQUENCE departments_seq owned by departments.id;