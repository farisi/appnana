-- Buat sequence untuk leave_requests
CREATE SEQUENCE leave_requests_seq START WITH 1 INCREMENT BY 50;

-- Buat tabel leave_requests
CREATE TABLE leave_requests (
    id BIGINT PRIMARY KEY DEFAULT nextval ('leave_requests_seq'),
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_days BIGINT NOT NULL,
    leave_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6)
);

-- Relasi ke tabel employees
ALTER TABLE leave_requests
ADD CONSTRAINT fk_leave_requests_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON UPDATE CASCADE ON DELETE RESTRICT;

-- Kaitkan sequence dengan kolom id
ALTER SEQUENCE leave_requests_seq OWNED BY leave_requests.id;