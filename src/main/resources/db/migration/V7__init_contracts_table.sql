CREATE SEQUENCE contracts_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE contracts (
    id BIGINT PRIMARY KEY DEFAULT nextval ('contracts_seq'),
    employee_id BIGINT NOT NULL,
    contract_type VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    salary DOUBLE PRECISION,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_contract_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE,
    CONSTRAINT chk_contract_type CHECK (
        contract_type IN (
            'PERMANENT',
            'CONTRACT',
            'INTERNSHIP',
            'FREELANCE'
        )
    )
);

ALTER SEQUENCE contracts_seq OWNED BY contracts.id;