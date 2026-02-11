-- =========================================================
--  V12__init_approval_flow_tables.sql
--  Tabel approval system (flow, steps, instances, histories)
-- =========================================================

-- 1️⃣ Sequence definitions
CREATE SEQUENCE approval_flows_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE approval_steps_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE approval_instances_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE approval_histories_seq START WITH 1 INCREMENT BY 50;

-- 2️⃣ Approval Flows
CREATE TABLE approval_flows (
    id BIGINT PRIMARY KEY DEFAULT nextval ('approval_flows_seq'),
    flow_name VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6)
);

ALTER SEQUENCE approval_flows_seq OWNED BY approval_flows.id;

ALTER TABLE approval_flows
ADD CONSTRAINT uk_flow_entity UNIQUE (flow_name, entity_type);

-- 3️⃣ Approval Steps
CREATE TABLE approval_steps (
    id BIGINT PRIMARY KEY DEFAULT nextval ('approval_steps_seq'),
    flow_id BIGINT NOT NULL,
    step_order INTEGER NOT NULL,
    approval_type VARCHAR(30) NOT NULL,
    approval_ref BIGINT,
    description TEXT,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_approval_steps_flow FOREIGN KEY (flow_id) REFERENCES approval_flows (id) ON DELETE CASCADE,
    CONSTRAINT chk_approval_type CHECK (
        approval_type IN (
            'DIVISION_HEAD',
            'DIRECT_MANAGER',
            'ROLE',
            'POSITION',
            'USER'
        )
    )
);

ALTER SEQUENCE approval_steps_seq OWNED BY approval_steps.id;

ALTER TABLE approval_steps
ADD CONSTRAINT uk_flow_step UNIQUE (flow_id, step_order);

-- 4️⃣ Approval Instances
CREATE TABLE approval_instances (
    id BIGINT PRIMARY KEY DEFAULT nextval ('approval_instances_seq'),
    flow_id BIGINT NOT NULL,
    entity_id BIGINT NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    applicant_id BIGINT NOT NULL,
    current_step INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_approval_instances_flow FOREIGN KEY (flow_id) REFERENCES approval_flows (id) ON DELETE CASCADE
);

ALTER TABLE approval_instances
ADD CONSTRAINT chk_ai_status CHECK (
    status IN (
        'IN_PROGRESS',
        'APPROVED',
        'REJECTED'
    )
);

ALTER SEQUENCE approval_instances_seq OWNED BY approval_instances.id;

CREATE INDEX idx_ai_entity ON approval_instances (entity_type, entity_id);

CREATE INDEX idx_ai_applicant ON approval_instances (applicant_id);

CREATE INDEX idx_ai_status ON approval_instances (status);

-- 5️⃣ Approval Histories
CREATE TABLE approval_histories (
    id BIGINT PRIMARY KEY DEFAULT nextval ('approval_histories_seq'),
    instance_id BIGINT NOT NULL,
    step_order INT NOT NULL,
    assigned_approver_id BIGINT NOT NULL,
    actual_approver_id BIGINT NULL,
    action VARCHAR(20) NOT NULL,
    note TEXT NULL,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_approval_histories_instance FOREIGN KEY (instance_id) REFERENCES approval_instances (id) ON DELETE CASCADE
);

ALTER SEQUENCE approval_histories_seq OWNED BY approval_histories.id;

CREATE INDEX idx_ah_instance ON approval_histories (instance_id);

CREATE INDEX idx_ah_instance_step ON approval_histories (instance_id, step_order);

CREATE INDEX idx_ah_actual_approver ON approval_histories (actual_approver_id);

ALTER TABLE approval_histories
ADD CONSTRAINT uk_instance_step UNIQUE (instance_id, step_order);

ALTER TABLE approval_histories
ADD CONSTRAINT chk_approval_action CHECK (
    action IN ('APPROVED', 'REJECTED')
);