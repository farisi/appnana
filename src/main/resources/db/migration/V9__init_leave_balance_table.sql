CREATE SEQUENCE leave_balance_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE leave_balance (
    id BIGINT NOT NULL DEFAULT nextval ('leave_balance_seq'),
    employee_id BIGINT,
    year SMALLINT,
    total_entitlement REAL,
    used_leave REAL,
    remain_leave REAL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT leave_balance_pkey PRIMARY KEY (id),
    CONSTRAINT fk_leave_balance_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON UPDATE CASCADE ON DELETE SET NULL
);

ALTER SEQUENCE leave_balance_seq OWNED BY leave_balance.id;