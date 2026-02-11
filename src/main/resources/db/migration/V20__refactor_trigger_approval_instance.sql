-- 1. Drop trigger dulu (dependency)
DROP TRIGGER IF EXISTS trg_auto_create_approval_instance ON leave_requests;

-- 2. Drop function
DROP FUNCTION IF EXISTS create_approval_instance_for_leave();

-- 3. Create function versi baru (tanpa is_active)
CREATE OR REPLACE FUNCTION create_approval_instance_for_leave()
RETURNS TRIGGER AS $$
DECLARE
    v_flow_id       BIGINT;
    v_position_id   BIGINT;
    v_department_id BIGINT;
BEGIN
    -- Ambil posisi & departemen employee
    SELECT position_id, department_id
    INTO v_position_id, v_department_id
    FROM employees
    WHERE id = NEW.employee_id;

    -- Cari approval flow paling spesifik
    SELECT af.id
    INTO v_flow_id
    FROM approval_flows af
    WHERE af.entity_type = 'LEAVE'
      AND (
            (af.selector_type = 'EMPLOYEE'   AND af.selector_ref = NEW.employee_id)
         OR (af.selector_type = 'POSITION'   AND af.selector_ref = v_position_id)
         OR (af.selector_type = 'DEPARTMENT' AND af.selector_ref = v_department_id)
         OR (af.selector_type IS NULL)
      )
    ORDER BY
      CASE af.selector_type
          WHEN 'EMPLOYEE'   THEN 1
          WHEN 'POSITION'   THEN 2
          WHEN 'DEPARTMENT' THEN 3
          ELSE 4
      END
    LIMIT 1;

    IF v_flow_id IS NULL THEN
        RAISE EXCEPTION
            'No approval flow found for LEAVE (employee %, position %, department %)',
            NEW.employee_id, v_position_id, v_department_id;
    END IF;

    -- Create approval instance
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
        NEW.employee_id,
        1,
        'IN_PROGRESS',
        NOW(),
        NOW()
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- 4. Recreate trigger
CREATE TRIGGER trg_auto_create_approval_instance
AFTER INSERT ON leave_requests
FOR EACH ROW
EXECUTE FUNCTION create_approval_instance_for_leave();
