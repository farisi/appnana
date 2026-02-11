# ENTITY RELATIONSHIP DIAGRAM (ERD)

## AppNana HR Management System

**Version:** 1.0  
**Date:** December 3, 2025  
**Status:** UPDATED ✅

---

## DATABASE OVERVIEW

AppNana uses PostgreSQL 15+ with 17 interconnected tables supporting:

- **Identity Management:** Users, Groups, Permisions
- **Employee Management:** Employees, Departments, Positions
- **Time Management:** Attendance, Leave Requests, Overtime
- **Employment Records:** Contracts
- **Workflow Management:** Approval flows, steps, instances, histories
- **Delegation Management:** Approver delegation, Department approvers

**Total Tables:** 17  
**Total Relationships:** 28+  

---

## COMPLETE ERD DIAGRAM

```text
┌─────────────────────────────────────────────────────────────────────────┐
│              APPNANA HR SYSTEM - ENTITY RELATIONSHIP DIAGRAM            │
│                         (17 Tables)                                      │
└─────────────────────────────────────────────────────────────────────────┘

                        ┌──────────────────┐
                        │     USERS        │
                        ├──────────────────┤
                        │ id (PK)          │
                        │ email* (U)       │
                        │ password         │
                        │ enabled          │
                        │ credentials_exp  │
                        └────────┬─────────┘
                                 │
                  ┌──────────────┼──────────────┐
                  │              │              │
                  │ (1:N)        │              │
                  ▼              │              │
      ┌──────────────────────┐   │              │
      │      GROUPS         │   │              │
      ├──────────────────────┤   │              │
      │ id (PK)              │   │              │
      │ group_name*          │   │              │
      └────────┬─────────────┘   │              │
               │                 │              │
               │ (N:M)           │ (1:1)        │
               │ via USER_GROUPS │              │
               │                 │              ▼
      ┌────────▼──────────────┐  │  ┌──────────────────────┐
      │  USER_GROUPS          │  │  │    EMPLOYEES         │
      ├─────────────────────── ┤  │  ├──────────────────────┤
      │ id (PK)                │  │  │ id (PK)              │
      │ user_id (FK)          │  │  │ user_id (U,FK)       │
      │ group_id (FK)         │  │  │ full_name*           │
      └─────────────────────── ┤  │  │ nik*                 │
                               │  │  │ gender               │
                               │  │  │ birth_date           │
                               │  │  │ email                │
                               │  │  │ phone                │
                               │  │  │ address              │
                               │  │  │ dept_id (FK)─┐       │
                               │  │  │ pos_id (FK) ─┼────┐  │
                               │  │  │ presence_num │    │  │
                               │  │  │ emp_status   │    │  │
                               │  │  └──────────┬──┘    │  │
                               │  │             │       │  │
                               │  │       (1:N) │       │  │
                               │  │             │       │  │
    ┌──────────────────────────────────────────┤       │  │
    │                                           │       │  │
    │         ┌──────────────────┐              │       │  │
    │         │  DEPARTMENTS     │              │       │  │
    │         ├──────────────────┤              │       │  │
    │         │ id (PK)          │◄─────────────┘       │  │
    │         │ dept_name*       │                      │  │
    │         └──────────────────┘                      │  │
    │                                                   │  │
    │         ┌─────────────────┐                       │  │
    │         │   POSITIONS     │                       │  │
    │         ├─────────────────┤                       │  │
    │         │ id (PK)         │◄──────────────────────┘  │
    │         │ pos_name*       │                          │
    │         └─────────────────┘                          │
    │                                                      │
    │     ┌──────────────────┐                            │
    │     │   CONTRACTS      │                            │
    │     ├──────────────────┤                            │
    │     │ id (PK)          │                            │
    │     │ emp_id (FK) ◄────┼────────────────────────────┘
    │     │ contract_type    │
    │     │ start_date*      │
    │     │ end_date         │
    │     │ salary           │
    │     └──────────────────┘
    │
    │  ┌──────────────────┐
    │  │  ATTENDANCE      │
    │  ├──────────────────┤
    │  │ id (PK)          │
    │  │ emp_id (FK) ──┐  │
    │  │ att_date*     │  │
    │  │ check_in      │  │
    │  │ check_out     │  │
    │  │ att_status    │  │
    │  └──────────────┘   │
    │                     │
    │  ┌──────────────────────────────┐
    │  │  LEAVE_BALANCE               │
    │  ├──────────────────────────────┤
    │  │ id (PK)                      │
    │  │ emp_id (FK) ─┬───────────────┘
    │  │ fiscal_year* │
    │  │ total_leave  │
    │  │ used_leave   │
    │  │ remain_leave │
    │  └──────────────────────────────┘
    │
    │  ┌──────────────────────────────────┐
    │  │   LEAVE_REQUESTS                 │
    │  ├──────────────────────────────────┤
    │  │ id (PK)                          │
    │  │ emp_id (FK) ─────────────────┐   │
    │  │ leave_type                    │   │
    │  │ start_date*                   │   │
    │  │ end_date*                     │   │
    │  │ total_days                    │   │
    │  │ reason                        │   │
    │  │ request_status                │   │
    │  └──────────────────────────┬────┘   │
    │                             │        │
    │                    ┌────────┴────────┴─────┐
    │                    │ Approval Workflow)    │
    │                    └──────────┬────────────┘
    │                               │
    │  ┌─────────────────────────────────────────────┐
    │  │   APPROVAL_FLOWS                            │
    │  ├─────────────────────────────────────────────┤
    │  │ id (PK)                                     │
    │  │ flow_name* (U)                              │
    │  │ entity_type (LEAVE_REQUEST, REIMBURSEMENT) │
    │  │ description                                 │
    │  └────────────┬────────────────────────────────┘
    │               │ (1:N)
    │               │
    │  ┌────────────▼──────────────────────────┐
    │  │   APPROVAL_STEPS                      │
    │  ├───────────────────────────────────────┤
    │  │ id (PK)                               │
    │  │ flow_id (FK)                          │
    │  │ step_order*                           │
    │  │ role (e.g., "MANAGER")                │
    │  │ approver_id (FK) → EMPLOYEES          │
    │  │ delegate_id (FK) → EMPLOYEES (NULL)   │
    │  │ description                           │
    │  └───────────────────────────────────────┘
    │
    │  ┌────────────────────────────────────────────┐
    │  │   APPROVAL_INSTANCES                       │
    │  ├────────────────────────────────────────────┤
    │  │ id (PK)                                    │
    │  │ flow_id (FK)                               │
    │  │ entity_id (leave_request_id, etc.)         │
    │  │ current_step                               │
    │  │ status (PENDING/APPROVED/REJECTED)         │
    │  └──────────┬─────────────────────────┬───────┘
    │             │                         │
    │    ┌────────┴─────────┐         ┌─────┴──────────────┐
    │    │ (1:N)            │         │                    │
    │    ▼                  ▼         ▼                    │
    │  ┌──────────────────────────────────────────┐       │
    │  │   APPROVAL_HISTORIES                     │       │
    │  │   (Replaces APPROVAL_ACTIONS table)      │       │
    │  ├──────────────────────────────────────────┤       │
    │  │ id (PK)                                  │       │
    │  │ instance_id (FK)◄────────────────────────┘       │
    │  │ step_order                                       │
    │  │ assigned_approver_id (who should approve)        │
    │  │ actual_approver_id (who actually approved)       │
    │  │ action (APPROVE/REJECT/RETURN)                   │
    │  │ note (remarks)                                   │
    │  │ responded_at                                     │
    │  └──────────────────────────────────────────┘
    │
    │  ┌──────────────────────────────────────────┐
    │  │   APPROVAL_DELEGATES                     │
    │  ├──────────────────────────────────────────┤
    │  │ id (PK)                                  │
    │  │ approver_id (FK) → EMPLOYEES (primary)   │
    │  │ delegate_id (FK) → EMPLOYEES             │
    │  │ delegation_start*                        │
    │  │ delegation_end*                          │
    │  │ is_active                                │
    │  └──────────────────────────────────────────┘
    │
    │  ┌──────────────────────────────────────────┐
    │  │   OVERTIMES                              │
    │  ├──────────────────────────────────────────┤
    │  │ id (PK)                                  │
    │  │ emp_id (FK) ───────────────────────────┐ │
    │  │ ot_date*                                │ │
    │  │ ot_hours                                │ │
    │  │ reason                                  │ │
    │  │ ot_status                               │ │
    │  │ converted_hours                         │ │
    │  └──────────────────────────────────────────┘ │
    │                                               │
    └───────────────────────────────────────────────┘

    ┌──────────────────────────────────────────────┐
    │  DEPARTMENT_APPROVERS                        │
    ├──────────────────────────────────────────────┤
    │ id (PK)                                      │
    │ department_id (FK) → DEPARTMENTS             │
    │ employee_id (FK) → EMPLOYEES                 │
    │ level (approval hierarchy level)             │
    │ is_active                                    │
    └──────────────────────────────────────────────┘

    ┌──────────────────────────────────────────────┐
    │  PERMISSIONS                                 │
    ├──────────────────────────────────────────────┤
    │ id (PK)                                      │
    │ permission_name* (U)                         │
    │ description                                  │
    └──────────────────────────────────────────────┘

    ┌──────────────────────────────────────────────┐
    │  GROUP_PERMISSIONS (Join Table)              │
    ├──────────────────────────────────────────────┤
    │ id (PK)                                      │
    │ group_id (FK) → GROUPS                       │
    │ permission_id (FK) → PERMISSIONS             │
    └──────────────────────────────────────────────┘
```

---

## TABLE SPECIFICATIONS

### APPROVAL_FLOWS

```text
Table: APPROVAL_FLOWS
├─ Purpose: Define approval workflow templates
├─ Primary Key: id (BIGSERIAL)
├─ Unique Constraints: flow_name
├─ Columns:
│  ├─ id: BIGSERIAL
│  ├─ flow_name: VARCHAR(100), UNIQUE, NOT NULL
│  ├─ entity_type: VARCHAR(100), NOT NULL (e.g., "LEAVE_REQUEST")
│  ├─ description: TEXT
│  ├─ created_at: TIMESTAMP DEFAULT NOW()
│  └─ updated_at: TIMESTAMP DEFAULT NOW()
└─ Relationships:
   ├─ 1:N → APPROVAL_STEPS (flow_id)
   └─ 1:N → APPROVAL_INSTANCES (flow_id)
```

### APPROVAL_STEPS

```text
Table: APPROVAL_STEPS
├─ Purpose: Define sequential steps within an approval flow
├─ Primary Key: id (BIGSERIAL)
├─ Foreign Keys: flow_id (APPROVAL_FLOWS)
├─ Columns:
│  ├─ id: BIGSERIAL
│  ├─ flow_id: BIGINT, NOT NULL (CASCADE)
│  ├─ step_order: INTEGER, NOT NULL
│  ├─ approval_type: VARCHAR,
│  ├─ approval_ref: BIGINT,
│  ├─ description: TEXT
│  ├─ created_at: TIMESTAMP DEFAULT NOW()
│  └─ updated_at: TIMESTAMP DEFAULT NOW()
└─ Relationships:
   ├─ N:1 ← APPROVAL_FLOWS (flow_id)
   └─ 1:N → APPROVAL_HISTORIES (step_order)
```

### APPROVAL_INSTANCES

```text
Table: APPROVAL_INSTANCES
├─ Purpose: Track approval workflow progress for specific requests
├─ Primary Key: id (BIGSERIAL)
├─ Foreign Key: flow_id (APPROVAL_FLOWS)
├─ Columns:
│  ├─ id: BIGSERIAL
│  ├─ flow_id: BIGINT, NOT NULL (CASCADE)
│  ├─ entity_id: BIGINT, NOT NULL (references entity being approved)
│  ├─ current_step: INTEGER, NOT NULL
│  ├─ status: VARCHAR(20), NOT NULL (PENDING/APPROVED/REJECTED)
│  ├─ created_at: TIMESTAMP DEFAULT NOW()
│  └─ updated_at: TIMESTAMP DEFAULT NOW()
└─ Relationships:
   ├─ N:1 ← APPROVAL_FLOWS (flow_id)
   └─ 1:N → APPROVAL_HISTORIES (instance_id)
```

### APPROVAL_HISTORIES

```text
Table: APPROVAL_HISTORIES
├─ Purpose: Complete audit trail of approval actions (replaces APPROVAL_ACTIONS)
├─ Primary Key: id (BIGSERIAL)
├─ Foreign Keys: instance_id (APPROVAL_INSTANCES)
├─ Columns:
│  ├─ id: BIGSERIAL
│  ├─ instance_id: BIGINT, NOT NULL (CASCADE)
│  ├─ step_order: INTEGER, NOT NULL (which step in flow)
│  ├─ assigned_approver_id: BIGINT, NOT NULL (who should approve)
│  ├─ actual_approver_id: BIGINT, NULL (who actually approved - may differ if delegated)
│  ├─ action: VARCHAR(20), NOT NULL (APPROVE/REJECT/RETURN)
│  ├─ note: TEXT, NULL (remarks/comments)
│  ├─ responded_at: TIMESTAMP, NULL (when action taken)
│  ├─ created_at: TIMESTAMP DEFAULT NOW()
│  └─ updated_at: TIMESTAMP DEFAULT NOW()
└─ Relationships:
   └─ N:1 ← APPROVAL_INSTANCES (instance_id)
```

### KEY SCHEMA CHANGES FROM PREVIOUS VERSION

**Removed Table:**

- `APPROVAL_ACTIONS` → Replaced by `APPROVAL_HISTORIES` for better clarity

**Updated Tables:**

- **APPROVAL_FLOWS:** Added `entity_type` field to distinguish approval types (LEAVE_REQUEST, REIMBURSEMENT, etc.)
- **APPROVAL_STEPS:**
  - Changed from `approver_id` (direct user) to `role` (string) + `approver_id` (employee)
  - Added `delegate_id` field for built-in delegation at step level
  - Now references EMPLOYEES instead of USERS

**New Table Structure:**

- **APPROVAL_HISTORIES** consolidates approval tracking with:
  - `assigned_approver_id`: Primary approver for audit trail
  - `actual_approver_id`: May differ if delegated
  - Complete action recording: APPROVE, REJECT, RETURN

---

## RELATIONSHIP CARDINALITIES

### One-to-Many (1:N) Relationships

| Parent             | Child              | Cardinality | Foreign Key | Cascade  |
| ------------------ | ------------------ | ----------- | ----------- | -------- |
| APPROVAL_FLOWS     | APPROVAL_STEPS     | 1:N         | flow_id     | CASCADE  |
| APPROVAL_FLOWS     | APPROVAL_INSTANCES | 1:N         | flow_id     | CASCADE  |
| APPROVAL_INSTANCES | APPROVAL_HISTORIES | 1:N         | instance_id | CASCADE  |
| EMPLOYEES          | CONTRACTS          | 1:N         | emp_id      | CASCADE  |
| EMPLOYEES          | ATTENDANCE         | 1:N         | emp_id      | CASCADE  |
| EMPLOYEES          | LEAVE_BALANCE      | 1:N         | emp_id      | CASCADE  |
| EMPLOYEES          | LEAVE_REQUESTS     | 1:N         | emp_id      | RESTRICT |
| EMPLOYEES          | OVERTIMES          | 1:N         | emp_id      | CASCADE  |
| DEPARTMENTS        | EMPLOYEES          | 1:N         | dept_id     | SET NULL |
| POSITIONS          | EMPLOYEES          | 1:N         | pos_id      | SET NULL |
| GROUPS             | GROUP_PERMISSIONS  | 1:N         | group_id    | CASCADE  |

### Many-to-One (N:1) Relationships

| Table     | References  | Foreign Key | Constraint           |
| --------- | ----------- | ----------- | -------------------- |
| USERS     | GROUPS      | group_id    | Restricts on delete  |
| EMPLOYEES | USERS       | user_id     | Unique (1:1 reverse) |
| EMPLOYEES | DEPARTMENTS | dept_id     | Restricts on delete  |
| EMPLOYEES | POSITIONS   | pos_id      | Restricts on delete  |

### Many-to-Many (N:M) Relationships

| Table 1 | Table 2     | Join Table        | Purpose               |
| ------- | ----------- | ----------------- | --------------------- |
| USERS   | GROUPS      | USER_GROUPS       | User group membership |
| GROUPS  | PERMISSIONS | GROUP_PERMISSIONS | Group permissions     |

---

## KEY CONSTRAINTS

### Unique Constraints

| Table          | Field           | Purpose                            |
| -------------- | --------------- | ---------------------------------- |
| USERS          | email           | Prevents duplicate user accounts   |
| EMPLOYEES      | nik             | Ensures unique national ID         |
| EMPLOYEES      | user_id         | One-to-one relationship with users |
| DEPARTMENTS    | dept_name       | One department per name            |
| POSITIONS      | pos_name        | One position per name              |
| APPROVAL_FLOWS | flow_name       | Unique workflow names              |
| PERMISSIONS    | permission_name | Unique permission names            |

### Check Constraints

| Table              | Field          | Rule                                                                    |
| ------------------ | -------------- | ----------------------------------------------------------------------- |
| EMPLOYEES          | gender         | IN ('M', 'F')                                                           |
| CONTRACTS          | contract_type  | IN ('PERMANENT', 'CONTRACT', 'INTERNSHIP', 'FREELANCE')                 |
| ATTENDANCE         | att_status     | IN ('PRESENT', 'ABSENT', 'SICK_LEAVE', 'ANNUAL_LEAVE', 'BUSINESS_TRIP') |
| LEAVE_REQUESTS     | request_status | IN ('PENDING', 'APPROVED', 'REJECTED', 'RETURNED')                      |
| OVERTIMES          | ot_status      | IN ('PENDING', 'APPROVED', 'REJECTED')                                  |
| APPROVAL_INSTANCES | status         | IN ('PENDING', 'APPROVED', 'REJECTED')                                  |
| APPROVAL_HISTORIES | action         | IN ('APPROVE', 'REJECT', 'RETURN')                                      |

---

**Document:** Entity Relationship Diagram  
**System:** AppNana HR Management System v0.0.1  
**Status:** UPDATED ✅  
**Last Updated:** December 3, 2025
