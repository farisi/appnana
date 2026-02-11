CREATE OR REPLACE FUNCTION create_approval_instance_for_leave()
RETURNS TRIGGER AS $$
DECLARE
    v_flow_id BIGINT;
BEGIN
    -- Cari approval flow untuk LEAVE
    SELECT id
    INTO v_flow_id
    FROM approval_flows
    WHERE entity_type = 'LEAVE'
      AND is_active = true
    ORDER BY id
    LIMIT 1;

    IF v_flow_id IS NULL THEN
        RAISE EXCEPTION
            'Approval flow for entity_type LEAVE is not configured';
    END IF;

    INSERT INTO approval_instances (
        flow_id,
        entity_type,
        entity_id,
        applicant_id,
        current_step,
        status,
        created_at,
        updated_at
    )
    VALUES (
        v_flow_id,
        'LEAVE',
        NEW.id,
        NEW.applicant_id,
        1,
        'IN_PROGRESS',
        NOW(),
        NOW()
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auto_create_approval_instance
AFTER INSERT ON leave_requests
FOR EACH ROW
EXECUTE FUNCTION create_approval_instance_for_leave();