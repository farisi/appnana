-- =========================================================
--  V14__init_department_approver_delegate.sql
--  Menambahkan tabel approver per departemen dan delegasi approver
-- =========================================================

CREATE SEQUENCE approval_delegates_seq START WITH 1 INCREMENT BY 50;

-- 3️⃣ Approval Delegate
CREATE TABLE approval_delegates (
    id BIGINT PRIMARY KEY DEFAULT nextval ('approval_delegates_seq'),
    approver_id BIGINT NOT NULL,
    delegate_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(6),
    CONSTRAINT fk_delegate_approver FOREIGN KEY (approver_id) REFERENCES employees (id) ON DELETE CASCADE,
    CONSTRAINT fk_delegate_delegate FOREIGN KEY (delegate_id) REFERENCES employees (id) ON DELETE CASCADE
);

ALTER SEQUENCE approval_delegates_seq OWNED BY approval_delegates.id;

COMMENT ON
TABLE approval_delegates IS 'Menentukan pengganti approver (delegate) bila approver utama berhalangan';