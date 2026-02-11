create SEQUENCE positions_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE positions (
    id BIGINT PRIMARY KEY DEFAULT nextval ('positions_seq'),
    name VARCHAR(40) UNIQUE NOT NULL,
    position_level varchar(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT chk_position_level CHECK (
        position_level IN (
            'DIRECTOR',
            'GENERAL_MANAGER',
            'DEPARTMENT_MANAGER',
            'ASSISTANT_MANAGER',
            'SUPERVISOR',
            'OFFICER',
            'ENTRY_LEVEL'
        )
    )
);

ALTER SEQUENCE positions_seq owned by positions.id;