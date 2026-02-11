CREATE SEQUENCE overtimes_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE overtimes (
    id BIGINT PRIMARY KEY DEFAULT nextval ('overtimes_seq'),
    employee_id BIGINT NOT NULL,
    overtime_date DATE NOT NULL,
    converted_leave FLOAT,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_overtime_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE,
    CONSTRAINT chk_approval_status CHECK (
        approval_status IN (
            'PENDING',
            'APPROVED',
            'REJECTED'
        )
    )
);

ALTER SEQUENCE overtimes_seq OWNED BY overtimes.id;