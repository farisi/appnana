CREATE SEQUENCE employees_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE employees (
    id BIGINT PRIMARY KEY DEFAULT nextval ('employees_seq'),
    fullname VARCHAR(40),
    nik VARCHAR(16) UNIQUE NOT NULL,
    sex VARCHAR(6),
    birthplace VARCHAR(40),
    date_of_birth DATE,
    marital_status VARCHAR(10),
    employee_status VARCHAR(14),
    email VARCHAR(80) UNIQUE,
    phone VARCHAR(15),
    address TEXT,
    user_id BIGINT UNIQUE,
    department_id BIGINT,
    position_id BIGINT,
    join_at DATE,
    presence_number SMALLINT UNIQUE,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_employee_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE SET NULL,
    CONSTRAINT fk_employee_position FOREIGN KEY (position_id) REFERENCES positions (id) ON DELETE SET NULL,
    CONSTRAINT chk_employee_sex CHECK (sex IN ('MALE', 'FEMALE')),
    CONSTRAINT chk_employee_marital CHECK (
        marital_status IN (
            'SINGLE',
            'MARRIED',
            'DIVORCED',
            'WIDOWED'
        )
    ),
    CONSTRAINT chk_employee_status CHECK (
        employee_status IN (
            'ACTIVE',
            'INACTIVE',
            'PROBATION',
            'TERMINATED'
        )
    )
);

-- Kaitkan sequence dengan kolom id
ALTER SEQUENCE employees_seq OWNED BY employees.id;