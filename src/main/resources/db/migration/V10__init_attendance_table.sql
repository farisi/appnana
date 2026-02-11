CREATE SEQUENCE IF NOT EXISTS attendance_seq START
WITH
    1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT PRIMARY KEY DEFAULT nextval ('attendance_seq'),
    created_at TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at TIMESTAMP(6) WITHOUT TIME ZONE,
    check_in TIME(6) WITHOUT TIME ZONE,
    check_out TIME(6) WITHOUT TIME ZONE,
    leave_at DATE,
    status VARCHAR(255),
    employee_id BIGINT,
    CONSTRAINT attendance_status_check CHECK (
        status IN (
            'PRESENT',
            'ABSENT',
            'SICK_LEAVE',
            'ANNUALL_LEAVE',
            'BUSINNESS_TRIP'
        )
    ),
    CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE SET NULL
);

ALTER SEQUENCE attendance_seq OWNED BY attendance.id;