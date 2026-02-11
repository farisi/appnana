ALTER TABLE approval_flows
ADD COLUMN selector_type VARCHAR(50);

ALTER TABLE approval_flows
ADD COLUMN selector_ref bigint;


ALTER TABLE approval_flows
ADD CONSTRAINT uk_approval_flow_unique
UNIQUE (entity_type, selector_type, selector_ref);


ALTER TABLE approval_flows
ADD CONSTRAINT chk_approval_flow_selector_type
CHECK (
    selector_type IS NULL
    OR selector_type IN (
        'POSITION',
        'DEPARTMENT',
        'EMPLOYEE'
    )
);


ALTER TABLE approval_flows
ADD CONSTRAINT chk_selector_pair
CHECK (
    (selector_type IS NULL AND selector_ref IS NULL)
    OR (selector_type IS NOT NULL AND selector_ref IS NOT NULL)
);

CREATE INDEX idx_approval_flows_entity
ON approval_flows (entity_type);

CREATE INDEX idx_approval_flows_selector
ON approval_flows (entity_type, selector_type, selector_ref);
