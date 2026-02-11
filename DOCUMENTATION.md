# APPNANA - HR Management System Documentation

**Last Updated:** December 3, 2025  
**System Name:** AppNana - Human Resource Management System  
**Version:** 0.0.1-SNAPSHOT  
**Technology Stack:** Spring Boot 3.5.5, Java 21, PostgreSQL, Thymeleaf, Spring Data JPA

---

## Table of Contents

1. [System Requirements Specification](#system-requirements-specification)
2. [Business Procedures](#business-procedures)
3. [Entity Relationship Diagram (ERD)](#entity-relationship-diagram-erd)
4. [UML Diagrams](#uml-diagrams)

---

## System Requirements Specification

### 1. Executive Summary

AppNana is a comprehensive Human Resource Management (HRM) system designed to manage employee data, attendance tracking, leave management, overtime management, contracts, and approval workflows. The system provides role-based access control, multi-level approval processes, and support for multiple languages (English and Indonesian).

### 2. System Overview

#### 2.1 Purpose

- Centralize HR operations and employee information management
- Automate leave and overtime approval workflows
- Track employee attendance and performance
- Manage employment contracts and benefits
- Provide hierarchical approval mechanisms with delegation support
- Support multi-language interface for global workforce

#### 2.2 Scope

The system manages:

- User authentication and authorization with role-based access control
- Employee master data (personal information, position, department)
- Employment contracts with different contract types
- Attendance records (check-in/check-out, daily status)
- Leave management (leave balance, leave requests with approval workflow)
- Overtime tracking and approval
- Multi-level approval workflows with delegation capabilities
- Department-wise approver configuration

#### 2.3 Technical Characteristics

- **Architecture:** MVC (Model-View-Controller) with Thymeleaf templates
- **Database:** PostgreSQL with Flyway migrations
- **Framework:** Spring Boot 3.5.5
- **ORM:** Hibernate JPA with Spring Data JPA
- **Query Framework:** JOOQ for complex queries
- **Authentication:** Spring Security
- **Java Version:** Java SE-21 LTS

### 3. Functional Requirements

#### 3.1 User Management and Authentication

- **FR1.1:** System shall support user registration with email, name, and password
- **FR1.2:** System shall enforce password expiry policies
- **FR1.3:** System shall support role-based access control (RBAC) through groups and permissions
- **FR1.4:** Users can be assigned to groups (roles)
- **FR1.5:** Groups can have multiple permissions
- **FR1.6:** Users can have individual permissions in addition to group permissions
- **FR1.7:** System shall support custom authentication failure handling

#### 3.2 Employee Management

- **FR2.1:** System shall maintain comprehensive employee records including:
  - Full name, NIK (National ID), gender, place of birth, date of birth
  - Marital status, email, phone, address
  - Department assignment, position assignment
  - Employee status (ACTIVE, INACTIVE, PROBATION, TERMINATED)
  - Join date, presence number
- **FR2.2:** Each employee can have unique NIK and email
- **FR2.3:** Employee can be linked to system user (one-to-one relationship)
- **FR2.4:** Employee status shall be restricted to predefined values
- **FR2.5:** Employees shall be categorized by gender (MALE, FEMALE)
- **FR2.6:** Marital status options: SINGLE, MARRIED, DIVORCED, WIDOWED

#### 3.3 Organizational Structure

- **FR3.1:** System shall support multiple departments
- **FR3.2:** Each department has unique name with description
- **FR3.3:** Positions shall have hierarchical levels:
  - DIRECTOR, GENERAL_MANAGER, DEPARTMENT_MANAGER
  - ASSISTANT_MANAGER, SUPERVISOR, OFFICER, ENTRY_LEVEL
- **FR3.4:** Positions can have descriptions
- **FR3.5:** Department approvers can be configured with hierarchy levels
- **FR3.6:** Approval delegates allow temporary delegation of approver responsibilities

#### 3.4 Contract Management

- **FR4.1:** System shall track employment contracts with:
  - Contract type (PERMANENT, CONTRACT, INTERNSHIP, FREELANCE)
  - Start date, end date
  - Salary information
  - Employee assignment
- **FR4.2:** Contracts support soft deletion (CASCADE delete with employee)
- **FR4.3:** Contract end dates can be null (open-ended contracts)

#### 3.5 Attendance Management

- **FR5.1:** System shall record daily attendance with:
  - Check-in and check-out times
  - Attendance date
  - Status (PRESENT, ABSENT, SICK_LEAVE, ANNUAL_LEAVE, BUSINESS_TRIP)
  - Employee assignment
- **FR5.2:** Attendance records can be updated/modified
- **FR5.3:** Status shall be restricted to predefined values

#### 3.6 Leave Management

- **FR6.1:** System shall maintain leave balance per employee per year with:
  - Total entitlement (allocated leave days)
  - Used leave (days taken)
  - Remaining leave (calculated: total - used)
- **FR6.2:** System shall process leave requests with:
  - Start date, end date
  - Total days calculation
  - Leave type (30-character field)
  - Status tracking (pending/approved/rejected)
  - Leave type validation against leave balance
- **FR6.3:** Leave requests support approval workflows
- **FR6.4:** Leave requests cannot be deleted if approved (RESTRICT policy)
- **FR6.5:** Employees cannot request leave beyond available balance

#### 3.7 Overtime Management

- **FR7.1:** System shall track overtime with:
  - Overtime date
  - Converted leave hours
  - Approval status (PENDING, APPROVED, REJECTED)
  - Employee assignment
- **FR7.2:** Overtime records include timestamps
- **FR7.3:** Approved overtime can be converted to leave balance

#### 3.8 Approval Workflow System

- **FR8.1:** System shall support multi-step approval flows defined by:
  - Flow name and entity type (e.g., LEAVE_APPROVAL)
  - Sequential steps with order and assigned roles
  - Step descriptions
- **FR8.2:** Approval instances track:
  - Associated flow and entity ID
  - Current step progress
  - Overall status (PENDING, APPROVED, REJECTED)
- **FR8.3:** Approval actions record:
  - Step order and assigned approver
  - Actual approver (can differ if delegated)
  - Action type (APPROVE, REJECT, RETURN)
  - Remarks/comments
  - Response timestamp
- **FR8.4:** Approval history maintains complete audit trail of all approval decisions
- **FR8.5:** System shall support approval delegation:
  - Delegate approver for specific date range
  - Maintain active/inactive status
  - Automatic delegation lookup during approval workflow

### 4. Non-Functional Requirements

#### 4.1 Performance

- **NFR1.1:** Database queries shall complete within 2 seconds for normal operations
- **NFR1.2:** System shall support concurrent users with connection pooling (HikariCP)
- **NFR1.3:** JOOQ queries shall be batch-optimized (batch size: 15)
- **NFR1.4:** Query plan cache size: 4096
- **NFR1.5:** Default batch fetch size: 50 entities

#### 4.2 Scalability

- **NFR2.1:** System uses sequences for ID generation (compatible with PostgreSQL)
- **NFR2.2:** Pagination support for large datasets
- **NFR2.3:** Lazy loading enabled for JPA relationships
- **NFR2.4:** Connection autocommit disabled for transaction control

#### 4.3 Security

- **NFR3.1:** Passwords shall be encrypted and stored securely
- **NFR3.2:** Password expiry enforcement with notification
- **NFR3.3:** Role-based access control on all modules
- **NFR3.4:** Audit trail for all approval actions
- **NFR3.5:** Foreign key constraints with CASCADE and RESTRICT policies
- **NFR3.6:** Timezone support (UTC)

#### 4.4 Availability

- **NFR4.1:** System uses Spring Boot Actuator for health monitoring
- **NFR4.2:** Database migration using Flyway (versioned schema management)
- **NFR4.3:** Clean database option disabled for data protection
- **NFR4.4:** Schema validation on migration

#### 4.5 Usability

- **NFR5.1:** Multi-language support (English, Indonesian)
- **NFR5.2:** Responsive web interface with Thymeleaf templates
- **NFR5.3:** CSS frameworks for UI consistency (Font Awesome 6.5.1)
- **NFR5.4:** Static resource versioning and caching (30-day cache)
- **NFR5.5:** GZIP compression for web responses

#### 4.6 Reliability

- **NFR6.1:** Database integrity constraints at schema level
- **NFR6.2:** Check constraints for enum-like fields
- **NFR6.3:** Cascade delete policies for data consistency
- **NFR6.4:** Unique constraints on business keys (NIK, email, etc.)

---

## Business Procedures

### 1. Employee Onboarding Process

```text
START
  ↓
[1] Create User Account
  - Assign email and password
  - Assign to group (role)
  - Grant individual permissions if needed
  ↓
[2] Create Employee Record
  - Link to user account (1:1 relationship)
  - Enter personal information (NIK, DOB, gender, address)
  - Assign to department
  - Assign position
  - Set employee status (PROBATION initially)
  ↓
[3] Create Employment Contract
  - Assign contract type (PERMANENT/CONTRACT/INTERNSHIP/FREELANCE)
  - Set start date and salary
  - Set end date (if applicable)
  ↓
[4] Initialize Leave Balance
  - Set year and total entitlement
  - Used leave = 0, Remaining = entitlement
  ↓
[5] System Ready for Operations
  - Employee can login
  - Employee appears in attendance system
  ↓
END
```

### 2. Daily Attendance Process

```text
START
  ↓
[1] Employee Check-In
  - System records check-in time
  - Associates with employee ID and date
  - Status initially: PENDING
  ↓
[2] Employee Works Throughout Day
  - May take breaks (not tracked in this version)
  ↓
[3] Employee Check-Out
  - System records check-out time
  - Updates attendance record
  ↓
[4] End-of-Day Status Update
  - HR/Manager reviews attendance
  - Confirms status:
    * PRESENT (both check-in and check-out recorded)
    * ABSENT (no check-in/check-out)
    * SICK_LEAVE (employee was on sick leave)
    * ANNUAL_LEAVE (employee used annual leave)
    * BUSINESS_TRIP (employee on official trip)
  ↓
[5] Attendance Record Finalized
  ↓
END
```

### 3. Leave Request and Approval Workflow

```text
START
  ↓
[1] Employee Initiates Leave Request
  - Select leave type
  - Specify start date and end date
  - System calculates total days
  - Validates against available leave balance
    ├─ If insufficient balance → REJECT REQUEST
    └─ If balance sufficient → Continue
  ↓
[2] Create Approval Instance
  - System creates approval instance for leave request
  - Sets initial status: PENDING
  - Sets current_step: 1
  - Associates with leave request entity
  ↓
[3] First Level Approval (Department Manager)
  - Approval notification sent to department approver
  - Approver can:
    ├─ APPROVE → Move to next step
    ├─ REJECT → End process, notify employee
    └─ RETURN → Send back to employee for modification
  ↓
[4] Multi-Level Approval (if configured)
  - Request moves through configured approval steps
  - Each level follows same approval pattern
  - If all levels APPROVE → Request APPROVED
  ↓
[5] Approval Completion
  - If APPROVED:
    ├─ Update leave balance (used_leave += total_days)
    ├─ Update attendance records for leave period
    ├─ Notify employee (APPROVED)
  - If REJECTED:
    ├─ Leave request status = REJECTED
    ├─ Notify employee (REJECTED)
  ↓
[6] Approval History Recorded
  - Complete audit trail maintained
  - All actions and approvers logged
  ↓
END
```

### 4. Approval Delegation Process

```text
START
  ↓
[1] Approver Unable to Handle Approvals
  - Approver going on leave
  - Approver on business trip
  - Approver temporarily unavailable
  ↓
[2] Create Delegation Record
  - Original approver: delegates from
  - Delegate employee: acts on behalf
  - Start date: delegation begins
  - End date: delegation expires
  - Set is_active = TRUE
  ↓
[3] During Delegation Period
  - Leave requests reach this approval level
  - System checks for active delegations
  - If delegation found:
    ├─ Notification sent to delegate instead
    └─ Delegate takes action
  ↓
[4] Delegation Ends
  - Delegation end_date reached
  - Set is_active = FALSE
  - Future requests go back to original approver
  ↓
[5] Post-Delegation
  - Approval history shows both approver and actual_approver
  - Complete audit trail maintained
  ↓
END
```

### 5. Overtime Management and Conversion Process

```text
START
  ↓
[1] Employee Works Overtime
  - Employee records overtime work date
  - System calculates hours worked beyond normal
  ↓
[2] Overtime Request Created
  - Employee submits overtime request
  - Specifies overtime date
  - System calculates converted leave hours
  - Initial status: PENDING
  ↓
[3] Overtime Approval
  - Department manager receives notification
  - Reviews overtime legitimacy
  - Can:
    ├─ APPROVE → Move to conversion
    ├─ REJECT → Deny overtime claim
  ↓
[4] Conversion to Leave (if approved)
  - Approved overtime hours converted to leave hours
  - Leave balance is updated (remain_leave += converted_leave)
  - Employee can use converted hours as leave
  ↓
[5] Overtime Record Finalized
  - Status: APPROVED
  - Conversion complete
  ↓
END
```

### 6. Department Approver Hierarchy Setup

```text
START
  ↓
[1] HR Defines Approval Levels
  - Level 1: Department Manager
  - Level 2: General Manager
  - Level 3: Director
  ↓
[2] Assign Approvers to Department
  - For each level, assign appropriate employee
  - Set is_active = TRUE
  - Create department_approvers records
  ↓
[3] Configure Approval Flow
  - Define approval flow (e.g., "LEAVE_APPROVAL")
  - Link to entity type
  - Create approval steps in sequence:
    ├─ Step 1: role "MANAGER", order 1
    ├─ Step 2: role "GENERAL_MANAGER", order 2
    └─ Step 3: role "DIRECTOR", order 3
  ↓
[4] Process Requests Using Flow
  - When leave request created:
    ├─ Create approval_instance
    ├─ Start at step 1
    └─ Route to appropriate department approver
  ↓
[5] Approvers Handle Requests
  - Each approver receives requests for their step
  - Takes action (APPROVE/REJECT/RETURN)
  - Request progresses to next step or completes
  ↓
END
```

### 7. Contract Management Process

```text
START
  ↓
[1] Contract Planning
  - Determine contract type:
    * PERMANENT: Long-term employment
    * CONTRACT: Fixed-term employment
    * INTERNSHIP: Student/training contract
    * FREELANCE: Project-based engagement
  ↓
[2] Create Contract Record
  - Link to employee
  - Set contract type
  - Set start date
  - Set end date (if applicable)
  - Set salary
  ↓
[3] Contract Active Period
  - Employee works under contract terms
  - Salary and benefits based on contract type
  ↓
[4] Contract Renewal Decision
  - If end_date approaching:
    ├─ RENEW: Create new contract record
    ├─ MODIFY: Update existing contract
    └─ TERMINATE: Set employee status to TERMINATED
  ↓
[5] Employee Termination (if applicable)
  - Update employee status to TERMINATED
  - Archive contract information
  - Generate exit documentation
  ↓
END
```

---

## Entity Relationship Diagram (ERD)

### ER Diagram in Text Format

```text
┌─────────────────────────────────────────────────────────────────────────────┐
│                          APPNANA HR SYSTEM - ERD                            │
└─────────────────────────────────────────────────────────────────────────────┘

                              ┌──────────────────┐
                              │   PERMISSIONS    │
                              ├──────────────────┤
                              │ id (PK)          │
                              │ permission       │
                              │ display_name     │
                              │ created_at       │
                              │ updated_at       │
                              └────────┬─────────┘
                                       │
                    ┌──────────────────┼──────────────────┐
                    │                  │                  │
                    │ (M:M)            │ (M:M)            │
                    ▼                  ▼                  ▼
        ┌─────────────────────┐  ┌───────────────────┐
        │ GROUP_PERMISSION    │  │ USER_PERMISSION   │
        ├─────────────────────┤  ├───────────────────┤
        │ group_id (PK,FK)    │  │ user_id (PK,FK)   │
        │ permission_id (PK,FK)  │ permission_id(PK,FK)
        └─────────────────────┘  └───────────────────┘
                    ▲                  ▲
                    │ (M:1)            │ (M:1)
                    │                  │
        ┌──────────────────┐  ┌──────────────────┐
        │     GROUPS       │  │      USERS       │
        ├──────────────────┤  ├──────────────────┤
        │ id (PK)          │◄─┤ group_id (FK)    │
        │ name (U)         │  │ id (PK)          │
        │ display_name     │  │ email (U)        │
        │ description      │  │ name             │
        │ created_at       │  │ password         │
        │ updated_at       │  │ password_expiry  │
        └──────────────────┘  │ created_at       │
                              │ updated_at       │
                              └────────┬─────────┘
                                       │
                                       │ (1:1)
                                       │
                              ┌────────▼─────────┐
                              │    EMPLOYEES     │
                              ├──────────────────┤
                              │ id (PK)          │
                              │ fullname         │
                              │ nik (U)          │
                              │ sex              │
                              │ birthplace       │
                              │ date_of_birth    │
                              │ marital_status   │
                              │ employee_status  │
                              │ email (U)        │
                              │ phone            │
                              │ address          │
                              │ user_id (U,FK)   │
                              │ department_id(FK)├──┐
                              │ position_id(FK)  ├──┐
                              │ join_at          │  │
                              │ presence_number  │  │
                              │ created_at       │  │
                              │ updated_at       │  │
                              └────────┬─────────┘  │
                                       │            │
                     ┌─────────────────┼────────────┤
                     │                 │            │
                     │ (M:1)           │ (M:1)      │
                     │                 │            │
        ┌────────────▼──────┐  ┌──────▼─────┐  ┌───▼─────────────┐
        │    CONTRACTS      │  │DEPARTMENTS │  │   POSITIONS     │
        ├───────────────────┤  ├────────────┤  ├─────────────────┤
        │ id (PK)           │  │ id (PK)    │  │ id (PK)         │
        │ employee_id(FK)   │  │ name (U)   │  │ name (U)        │
        │ contract_type     │  │ description│  │ position_level  │
        │ start_date        │  │ created_at │  │ description     │
        │ end_date          │  │ updated_at │  │ created_at      │
        │ salary            │  └────────────┘  │ updated_at      │
        │ created_at        │                  └─────────────────┘
        │ updated_at        │
        └───────────────────┘

                              ┌──────────────────────┐
                              │   ATTENDANCE         │
                              ├──────────────────────┤
                              │ id (PK)              │
                              │ employee_id (FK)────┐
                              │ check_in             │
                              │ check_out            │
                              │ leave_at             │
                              │ status               │
                              │ created_at           │
                              │ updated_at           │
                              └──────────────────────┘

                              ┌──────────────────────┐
                              │   LEAVE_BALANCE      │
                              ├──────────────────────┤
                              │ id (PK)              │
                              │ employee_id (FK)────┐
                              │ year                 │
                              │ total_entitlement    │
                              │ used_leave           │
                              │ remain_leave         │
                              │ created_at           │
                              │ updated_at           │
                              └──────────────────────┘

                              ┌──────────────────────┐
                              │   LEAVE_REQUESTS     │
                              ├──────────────────────┤
                              │ id (PK)              │
                              │ employee_id (FK)────┐
                              │ start_date           │
                              │ end_date             │
                              │ total_days           │
                              │ leave_type           │
                              │ status               │
                              │ created_at           │
                              │ updated_at           │
                              └──────────────────────┘

                              ┌──────────────────────┐
                              │   OVERTIMES          │
                              ├──────────────────────┤
                              │ id (PK)              │
                              │ employee_id (FK)────┐
                              │ overtime_date        │
                              │ converted_leave      │
                              │ approval_status      │
                              │ created_at           │
                              │ updated_at           │
                              └──────────────────────┘

        ┌──────────────────────┐         ┌──────────────────────┐
        │  APPROVAL_FLOWS      │         │  APPROVAL_INSTANCES  │
        ├──────────────────────┤         ├──────────────────────┤
        │ id (PK)              │◄────────│ flow_id (FK)         │
        │ flow_name (U)        │         │ id (PK)              │
        │ entity_type          │         │ entity_id            │
        │ description          │         │ current_step         │
        │ created_at           │         │ status               │
        │ updated_at           │         │ created_at           │
        └──────────────────────┘         │ updated_at           │
                    │                    └──────────┬───────────┘
                    │ (1:M)                         │
                    │                   ┌───────────┼─────────────┐
                    │                   │           │             │
                    │                   │ (1:M)     │ (1:M)       │
                    │                   ▼           ▼             ▼
        ┌──────────────────────┐  ┌──────────────────────┐  ┌──────────────────┐
        │  APPROVAL_STEPS      │  │ APPROVAL_HISTORIES   │  │ APPROVAL_ACTIONS │
        ├──────────────────────┤  ├──────────────────────┤  ├──────────────────┤
        │ id (PK)              │  │ id (PK)              │  │ id (PK)          │
        │ flow_id (FK)         │  │ instance_id (FK)     │  │ instance_id (FK) │
        │ step_order           │  │ step_order           │  │ step_order       │
        │ role                 │  │ assigned_approver_id │  │ action_by        │
        │ description          │  │ actual_approver_id   │  │ action           │
        │ created_at           │  │ action               │  │ remarks          │
        │ updated_at           │  │ note                 │  │ action_at        │
        └──────────────────────┘  │ responded_at         │  └──────────────────┘
                                  │ created_at           │
                                  │ updated_at           │
                                  └──────────────────────┘

        ┌──────────────────────────┐  ┌──────────────────────────┐
        │ DEPARTMENT_APPROVERS     │  │ APPROVAL_DELEGATES       │
        ├──────────────────────────┤  ├──────────────────────────┤
        │ id (PK)                  │  │ id (PK)                  │
        │ department_id (FK)──┐    │  │ approver_id (FK)──┐      │
        │ employee_id (FK)   │    │  │ delegate_id (FK)  │      │
        │ level              │    │  │ start_date        │      │
        │ is_active          │    │  │ end_date          │      │
        │ created_at         │    │  │ is_active         │      │
        │ updated_at         │    │  │ created_at        │      │
        └────────────────────┼────┘  │ updated_at        │      │
                             │       └───────────┬───────┘      │
                             │                   │               │
                             │   ┌───────────────┼───────────────┘
                             │   │               │
                             │   │ (M:1)         │ (M:1)
                             └───┼───────────────┘
                                 │
                            Points to EMPLOYEES
```

### Table Relationships Summary

| From Table | To Table | Relationship | Foreign Key | Cascade |
|-----------|----------|--------------|------------|---------|
| USERS | GROUPS | M:1 | group_id | - |
| USERS | PERMISSIONS | M:M | (via USER_PERMISSION) | CASCADE |
| GROUPS | PERMISSIONS | M:M | (via GROUP_PERMISSION) | CASCADE |
| EMPLOYEES | USERS | 1:1 | user_id | SET NULL |
| EMPLOYEES | DEPARTMENTS | M:1 | department_id | SET NULL |
| EMPLOYEES | POSITIONS | M:1 | position_id | SET NULL |
| CONTRACTS | EMPLOYEES | M:1 | employee_id | CASCADE |
| ATTENDANCE | EMPLOYEES | M:1 | employee_id | SET NULL |
| LEAVE_BALANCE | EMPLOYEES | M:1 | employee_id | SET NULL |
| LEAVE_REQUESTS | EMPLOYEES | M:1 | employee_id | RESTRICT |
| OVERTIMES | EMPLOYEES | M:1 | employee_id | CASCADE |
| APPROVAL_FLOWS | APPROVAL_STEPS | 1:M | flow_id | CASCADE |
| APPROVAL_FLOWS | APPROVAL_INSTANCES | 1:M | flow_id | CASCADE |
| APPROVAL_INSTANCES | APPROVAL_HISTORIES | 1:M | instance_id | CASCADE |
| APPROVAL_INSTANCES | APPROVAL_ACTIONS | 1:M | instance_id | CASCADE |
| DEPARTMENT_APPROVERS | DEPARTMENTS | M:1 | department_id | CASCADE |
| DEPARTMENT_APPROVERS | EMPLOYEES | M:1 | employee_id | CASCADE |
| APPROVAL_DELEGATES | EMPLOYEES | M:1 | approver_id, delegate_id | CASCADE |

---

## UML Diagrams

### 1. Class Diagram - Core Entity Model

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                     APPNANA HR SYSTEM - CLASS DIAGRAM                        │
└──────────────────────────────────────────────────────────────────────────────┘

┌────────────────────────────────┐
│        Permission               │
├────────────────────────────────┤
│ - id: Long                      │
│ - permission: String            │
│ - displayName: String           │
│ - createdAt: LocalDateTime      │
│ - updatedAt: LocalDateTime      │
├────────────────────────────────┤
│ + getId(): Long                 │
│ + setPermission(String): void   │
└────────────────────────────────┘
         △
         │ inherits
         │

┌────────────────────────────────┐         ┌──────────────────────────┐
│         Group                   │         │      User                │
├────────────────────────────────┤◄────────├──────────────────────────┤
│ - id: Integer                   │1    *  │ - id: Long               │
│ - name: String                  │        │ - email: String          │
│ - displayName: String           │        │ - name: String           │
│ - description: String           │        │ - password: String       │
│ - permissions: Set<Permission>  │        │ - passwordExpiredAt: Date│
│ - createdAt: LocalDateTime      │        │ - group: Group           │
│ - updatedAt: LocalDateTime      │        │ - permissions: Set       │
├────────────────────────────────┤        │ - createdAt: LocalDateTime
│ + getId(): Integer              │        │ - updatedAt: LocalDateTime
│ + getName(): String             │        ├──────────────────────────┤
│ + addPermission(Permission)     │        │ + getId(): Long          │
│ + removePermission(Permission)  │        │ + getEmail(): String     │
└────────────────────────────────┘        │ + setPassword(String)    │
                                           │ + validatePassword()     │
                                           └──────────────────────────┘
                                                      △
                                                      │ 1:1
                                                      │
                                        ┌─────────────▼──────────┐
                                        │     Employee           │
                                        ├────────────────────────┤
                                        │ - id: Long             │
                                        │ - fullName: String     │
                                        │ - nik: String          │
                                        │ - sex: String          │
                                        │ - birthPlace: String   │
                                        │ - dateOfBirth: Date    │
                                        │ - maritalStatus: Enum  │
                                        │ - employeeStatus: Enum │
                                        │ - email: String        │
                                        │ - phone: String        │
                                        │ - address: String      │
                                        │ - user: User           │
                                        │ - department: Dept     │
                                        │ - position: Position   │
                                        │ - joinAt: Date         │
                                        │ - presenceNumber: Int  │
                                        ├────────────────────────┤
                                        │ + getId(): Long        │
                                        │ + getFullName(): String│
                                        │ + getEmployeeStatus()  │
                                        │ + isActive(): Boolean  │
                                        └────────────────────────┘
                                                △    △
                                          M:1 /      \ M:1
                                            /          \
                        ┌───────────────────┘            └──────────────────┐
                        │                                                    │
        ┌───────────────▼────────────┐                    ┌─────────────────▼─┐
        │     Department              │                    │     Position       │
        ├─────────────────────────────┤                    ├────────────────────┤
        │ - id: Integer               │                    │ - id: Integer      │
        │ - name: String              │                    │ - name: String     │
        │ - description: String       │                    │ - positionLevel    │
        │ - employees: Set<Employee>  │                    │ - description      │
        │ - approvers: Set<DeptApprv> │                    ├────────────────────┤
        │ - createdAt: LocalDateTime  │                    │ + getId(): Integer │
        │ - updatedAt: LocalDateTime  │                    │ + getLevel()       │
        ├─────────────────────────────┤                    └────────────────────┘
        │ + getId(): Integer          │
        │ + getName(): String         │
        │ + addEmployee(Employee)     │
        └─────────────────────────────┘

┌────────────────────────────────┐
│       Contract                  │
├────────────────────────────────┤
│ - id: Long                      │
│ - employee: Employee            │
│ - contractType: Enum            │
│ - startDate: LocalDate          │
│ - endDate: LocalDate            │
│ - salary: Double                │
│ - createdAt: LocalDateTime      │
│ - updatedAt: LocalDateTime      │
├────────────────────────────────┤
│ + getId(): Long                 │
│ + getContractType(): String     │
│ + isActive(): Boolean           │
└────────────────────────────────┘
         △
         │ M:1
         │
    references Employee

┌────────────────────────────────┐     ┌────────────────────────────────┐
│     Attendance                  │     │    LeaveBalance                │
├────────────────────────────────┤     ├────────────────────────────────┤
│ - id: Long                      │     │ - id: Long                     │
│ - employee: Employee            │     │ - employee: Employee           │
│ - checkIn: LocalTime            │     │ - year: Short                  │
│ - checkOut: LocalTime           │     │ - totalEntitlement: Real       │
│ - leaveAt: LocalDate            │     │ - usedLeave: Real              │
│ - status: Enum                  │     │ - remainLeave: Real            │
│ - createdAt: LocalDateTime      │     │ - createdAt: LocalDateTime     │
│ - updatedAt: LocalDateTime      │     │ - updatedAt: LocalDateTime     │
├────────────────────────────────┤     ├────────────────────────────────┤
│ + getId(): Long                 │     │ + getId(): Long                │
│ + getStatus(): String           │     │ + getRemainLeave(): Real       │
│ + isPresent(): Boolean          │     │ + addUsedLeave(Real): void     │
└────────────────────────────────┘     │ + resetBalance(): void         │
         △                             └────────────────────────────────┘
         │ M:1                                  △
         │                                      │ M:1
    references Employee              references Employee

┌────────────────────────────────┐     ┌────────────────────────────────┐
│    LeaveRequest                 │     │      Overtime                  │
├────────────────────────────────┤     ├────────────────────────────────┤
│ - id: Long                      │     │ - id: Long                     │
│ - employee: Employee            │     │ - employee: Employee           │
│ - startDate: LocalDate          │     │ - overtimeDate: LocalDate      │
│ - endDate: LocalDate            │     │ - convertedLeave: Float        │
│ - totalDays: Long               │     │ - approvalStatus: Enum         │
│ - leaveType: String             │     │ - createdAt: LocalDateTime     │
│ - status: String                │     │ - updatedAt: LocalDateTime     │
│ - createdAt: LocalDateTime      │     ├────────────────────────────────┤
│ - updatedAt: LocalDateTime      │     │ + getId(): Long                │
├────────────────────────────────┤     │ + isApproved(): Boolean        │
│ + getId(): Long                 │     │ + getStatus(): String          │
│ + getTotalDays(): Long          │     └────────────────────────────────┘
│ + calculateDays(): Long         │              △
│ + isApproved(): Boolean         │              │ M:1
└────────────────────────────────┘         references Employee
         △
         │ M:1
         │
    references Employee
```

### 2. Sequence Diagram - Leave Request Approval Flow

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│           LEAVE REQUEST APPROVAL WORKFLOW SEQUENCE DIAGRAM                   │
└──────────────────────────────────────────────────────────────────────────────┘

ACTORS: Employee, System, ApprovalEngine, DeptManager, LeaveService

Employee              System               ApprovalEngine        DeptManager
   │                   │                        │                    │
   │─ Submit Leave ───>│                        │                    │
   │   Request         │                        │                    │
   │                   │─ Validate Balance ───>│                    │
   │                   │   & Calculate Days    │                    │
   │                   │<─ Return Validation ──│                    │
   │                   │                        │                    │
   │                   │─ Create Approval Instance                   │
   │                   │   (status: PENDING,                         │
   │                   │    current_step: 1)                         │
   │                   │                        │                    │
   │                   │─ Get Approver for Step 1                    │
   │                   │   and Department                            │
   │                   │                        │                    │
   │                   │─ Check for Delegation                       │
   │                   │   (if approver unavailable)                 │
   │                   │                        │                    │
   │                   │─ Send Notification ──────────────────────>│
   │                   │                        │                    │
   │                   │<─ Approval Received ──────────────────────│
   │                   │                        │                    │
   │                   │─ Create Approval Action Record             │
   │                   │   (action: APPROVE/REJECT/RETURN)          │
   │                   │                        │                    │
   │                   │─ If APPROVE & More Steps ─────────────────│
   │                   │   Move to Next Step                         │
   │                   │   (current_step++)                          │
   │                   │   Repeat notification loop                  │
   │                   │                        │                    │
   │                   │─ If APPROVE & Last Step                    │
   │                   │   OR REJECT/RETURN                          │
   │                   │   Update Leave Balance                      │
   │                   │   Update Attendance Records                 │
   │                   │   Set Final Status                          │
   │                   │                        │                    │
   │<─ Send Notification ─ Workflow Complete ──                    │
   │   (APPROVED/REJECTED)                      │                    │
   │                   │                        │                    │
```

### 3. State Diagram - Approval Instance Status

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│              APPROVAL INSTANCE STATE TRANSITION DIAGRAM                      │
└──────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────┐
                              │   CREATED   │
                              └──────┬──────┘
                                     │
                                     │ initialize()
                                     ▼
                              ┌─────────────┐
                              │  PENDING    │◄──────────────┐
                              └──────┬──────┘               │
                                     │                      │ RETURN
                    ┌────────────────┼────────────────┐    │
                    │                │                │    │
           APPROVE  │      REJECT    │         RETURN │────┘
                    ▼                ▼                ▼
            ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
            │ IN_PROGRESS  │  │   REJECTED   │  │  RETURNED    │
            └──────┬───────┘  └──────────────┘  └──────────────┘
                   │
         ┌─────────┴─────────┐
         │                   │
      (More Steps)    (Last Step)
         │                   │
         ▼                   ▼
    ┌─────────┐         ┌──────────┐
    │ PENDING │         │ APPROVED │
    └─────────┘         └──────────┘
      (continue)

    Legend:
    ─────> Action
    ├─────> Decision
```

### 4. Activity Diagram - Overtime Processing

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                    OVERTIME PROCESSING ACTIVITY DIAGRAM                      │
└──────────────────────────────────────────────────────────────────────────────┘

                         START
                           │
                           ▼
                   ┌───────────────┐
                   │ Employee Works│
                   │  Overtime     │
                   └───────┬───────┘
                           │
                           ▼
                  ┌──────────────────┐
                  │ Submit Overtime  │
                  │ Request          │
                  │ - Date           │
                  │ - Hours          │
                  └────────┬─────────┘
                           │
                           ▼
                  ┌──────────────────┐
                  │ Calculate        │
                  │ Leave Conversion │
                  │ (hours to days)  │
                  └────────┬─────────┘
                           │
                           ▼
                  ┌──────────────────┐
                  │ Create OT Record │
                  │ Status: PENDING  │
                  └────────┬─────────┘
                           │
                           ▼
              ┌────────────────────────┐
              │ Send to DeptManager    │
              │ for Approval           │
              └────────┬───────────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        │ APPROVE      │ REJECT       │ NO RESPONSE
        ▼              ▼              ▼
    ┌─────────┐  ┌────────┐  ┌──────────────┐
    │ APPROVED│  │REJECTED│  │ PENDING      │
    └────┬────┘  └────────┘  │ (Escalate)   │
         │                   └──────────────┘
         ▼
    ┌──────────────┐
    │ Update Leave │
    │ Balance      │
    │ remain_leave+│
    │ conversion   │
    └────────┬─────┘
             │
             ▼
        ┌────────────┐
        │  COMPLETE  │
        │  Notify EE │
        └─────┬──────┘
              │
              ▼
            END
```

### 5. Component Diagram - System Architecture

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                    APPNANA SYSTEM COMPONENT DIAGRAM                          │
└──────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │  Thymeleaf   │  │     HTML     │  │     CSS      │  │ JavaScript   │   │
│  │  Templates   │  │  Templates   │  │   Files      │  │  (Frontend)  │   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
                                      │ HTTP/HTTPS
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                       APPLICATION LAYER                                     │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │              Spring Security (Authentication & Authorization)        │  │
│  │  - UserDetailsService  - PasswordEncoder  - AccessControl            │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐            │
│  │  Controllers    │  │  Controllers    │  │  Controllers    │            │
│  │  (Web Layer)    │  │  (API Layer)    │  │  (Error Handler)│            │
│  │ - UserControl   │  │ - EmployeeAPI  │  │ - ErrorHandler  │            │
│  │ - EmpControl    │  │ - LeaveAPI     │  └─────────────────┘            │
│  │ - LeaveControl  │  │ - OvertimeAPI  │                                  │
│  └────────┬────────┘  └────────┬────────┘                                  │
│           │                    │                                           │
│           └────────┬───────────┘                                           │
│                    │                                                       │
│  ┌─────────────────▼──────────────────────────────────────────────────┐   │
│  │                    SERVICE LAYER                                   │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐             │   │
│  │  │ UserService  │  │ EmpService   │  │ LeaveService │             │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘             │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐             │   │
│  │  │OvertimeServ  │  │ApprovalServ  │  │AttendanceServ             │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘             │   │
│  └────────┬───────────────────────────────────────────────────────┘   │
│           │                                                           │
│  ┌────────▼────────────────────────────────────────────────────────┐  │
│  │              REPOSITORY LAYER (Data Access)                    │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │  │
│  │  │UserRepository   │EmployeeRepo │  │LeaveReqRepo │  ┌──────┐  │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  │ JOOQ │  │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  │Query │  │  │
│  │  │OverTimeRepo │  │ApprovalRepo │  │ AttendRepo  │  │Engine│  │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  └──────┘  │  │
│  └────────┬───────────────────────────────────────────────────────┘  │
│           │                                                           │
│  ┌────────▼────────────────────────────────────────────────────────┐  │
│  │  DOMAIN/ENTITY LAYER (Business Models)                         │  │
│  │  - User, Employee, Contract, Attendance                         │  │
│  │  - LeaveRequest, Overtime, LeaveBalance                         │  │
│  │  - ApprovalFlow, ApprovalInstance, ApprovalAction               │  │
│  │  - Department, Position, Group, Permission                      │  │
│  └────────┬───────────────────────────────────────────────────────┘  │
│           │                                                           │
└───────────┼───────────────────────────────────────────────────────────┘
            │
            │ Spring Data JPA / Hibernate
            │ Entity Manager, Session Factory
            │
            ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                       DATA ACCESS LAYER                                     │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌────────────────────────────────────────────────────────────────────┐   │
│  │  Connection Pool (HikariCP)                                        │   │
│  │  - autocommit: disabled (transaction control)                      │   │
│  │  - max_pool_size: optimized                                        │   │
│  └────────────────┬───────────────────────────────────────────────────┘   │
│                   │                                                        │
│  ┌────────────────▼───────────────────────────────────────────────────┐   │
│  │  PostgreSQL Database Engine                                        │   │
│  │  - Sequences for ID generation                                     │   │
│  │  - CHECK Constraints (enum validation)                             │   │
│  │  - Foreign Key Constraints (Referential Integrity)                 │   │
│  │  - Indexes for performance optimization                            │   │
│  └────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 6. Object-Oriented Patterns Used

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                    DESIGN PATTERNS IN APPNANA                                │
└──────────────────────────────────────────────────────────────────────────────┘

1. Repository Pattern
   ├─ UserRepository extends JpaRepository
   ├─ EmployeeRepository extends JpaRepository
   ├─ LeaveRequestRepository extends JpaRepository
   └─ Used for data access abstraction

2. Service Layer Pattern
   ├─ UserService (business logic for users)
   ├─ EmployeeService (employee management)
   ├─ LeaveService (leave request processing)
   ├─ ApprovalService (approval workflow management)
   └─ Separates business logic from controllers

3. DAO (Data Access Object) Pattern
   ├─ Repository interfaces
   ├─ Query methods with custom finders
   └─ Dynamic query builders (JOOQ)

4. MVC (Model-View-Controller) Pattern
   ├─ Models: Entity classes (User, Employee, etc.)
   ├─ Views: Thymeleaf templates
   └─ Controllers: Web request handlers

5. Dependency Injection Pattern
   ├─ Spring manages bean creation
   ├─ @Autowired for service injection
   ├─ Constructor injection recommended
   └─ Loose coupling of components

6. Template Method Pattern
   ├─ ApprovalService.processApproval()
   ├─ Common steps, specific implementations
   └─ Extendable for different approval types

7. Strategy Pattern
   ├─ Different approval strategies (single, multi-level)
   ├─ Different leave types with different rules
   └─ Contract types with different handling

8. Observer Pattern (Spring Events)
   ├─ Approval notifications
   ├─ Leave request events
   └─ Async processing via ApplicationEvent

9. Factory Pattern
   ├─ UserDetailsFactory
   ├─ ApprovalFlowFactory
   └─ Used for object creation

10. Singleton Pattern
    ├─ Spring Beans (default scope: SINGLETON)
    ├─ Services are singletons
    └─ Repositories are singletons
```

---

## Database Schema Details

### Field Constraints and Business Rules

#### USERS Table

- Email must be unique globally
- Password must be encrypted (BCrypt recommended)
- Password expiry enforced at application level
- Group assignment is optional but recommended
- User can have individual permissions + group permissions

#### EMPLOYEES Table

- NIK (National Identity Number) must be unique
- Email must be unique if provided
- Sex field restricted to: MALE, FEMALE
- Marital Status: SINGLE, MARRIED, DIVORCED, WIDOWED
- Employee Status: ACTIVE, INACTIVE, PROBATION, TERMINATED
- One-to-one relationship with USERS table (optional)
- One-to-many relationships with CONTRACTS, ATTENDANCE, LEAVE_BALANCE

#### LEAVE_REQUESTS Table

- Total days calculated from (end_date - start_date)
- Status tracks approval workflow state
- Cannot be deleted if approved (RESTRICT policy)
- Leave type is free text (max 30 chars)
- Department validation against employee's department

#### APPROVAL_INSTANCES Table

- Tracks approval workflow progress
- Current_step indicates which step is active
- Status: PENDING, APPROVED, REJECTED
- Entity_id links to the request being approved
- Audit trail in APPROVAL_HISTORIES table

#### APPROVAL_ACTIONS Table

- Records each action taken on an approval
- Action types: APPROVE, REJECT, RETURN
- actual_approver_id tracks delegation (if applicable)
- action_at timestamp for audit trail

---

## Configuration and Deployment

### Spring Boot Application Properties

- Spring Version: 3.5.5
- Java Compatibility: Java 21
- Database: PostgreSQL (JDBC)
- ORM: Hibernate with Spring Data JPA
- Query Framework: JOOQ with PostgreSQL dialect
- Template Engine: Thymeleaf
- Security: Spring Security

### Database Migration

- Tool: Flyway
- Baseline on migrate: Enabled
- Clean disabled: True (data protection)
- Schema validation on migrate: Enabled
- Migration location: `classpath:db/migration`

### Performance Tuning

- JDBC batch size: 15
- Query plan cache: 4096 entries
- Default batch fetch size: 50
- Pagination over collection fetch validation: Enabled
- Connection autocommit: Disabled (transaction control)

### Logging

- Default Log Level: INFO
- Spring Framework logs: INFO level
- Thymeleaf cache: Disabled (development)
- DataSource Proxy: DEBUG (SQL logging)

### Static Resources

- Versioning: Enabled (content-based)
- Cache duration: 30 days
- Compression: GZIP enabled
- MIME types compressed: JSON, XML, HTML, JavaScript, CSS

### Internationalization (i18n)

- Default locale: en_US
- Locale resolver: Fixed
- Message bundles: messages, menus, tables
- Supports: English (en) and Indonesian (id)

---

## System Limitations and Future Enhancements

### Current Limitations

1. Single approval flow definition (not context-aware)
2. No workflow versioning (changes affect all active instances)
3. Limited to time-based delegation (no condition-based)
4. No mobile interface (web-only)
5. No real-time notifications (application event based)
6. Limited reporting capabilities
7. No audit logging of data changes (only approval actions)

### Recommended Enhancements

1. **Multi-tenant Support:** Each organization as separate tenant
2. **Advanced Reporting:** BI integration, custom report builder
3. **Mobile Application:** React Native/Flutter app
4. **Real-time Notifications:** WebSocket for instant updates
5. **API Versioning:** RESTful API with versioning
6. **Workflow Engine:** More advanced approval rules
7. **Performance Analytics:** Employee metrics and KPIs
8. **Document Management:** Contract and document storage
9. **Integration Capabilities:** Third-party HR system integration
10. **Audit Logging:** Comprehensive data change audit trail

---

## Document Metadata

| Attribute | Value |
|-----------|-------|
| System Name | AppNana |
| Version | 0.0.1-SNAPSHOT |
| Last Updated | December 3, 2025 |
| Document Type | System Design Documentation |
| Language | English |
| Format | Markdown |
| Author Organization | HR Department |
| Audience | Developers, Business Analysts, Project Managers |

---

## Glossary of Terms

| Term | Definition |
|------|-----------|
| ERD | Entity Relationship Diagram - visual representation of database schema |
| UML | Unified Modeling Language - standardized notation for system design |
| RBAC | Role-Based Access Control - security model based on user roles |
| JPA | Java Persistence API - ORM standard for Java |
| JOOQ | Java Object Oriented Querying - query builder framework |
| Flyway | Database migration tool for versioned schema management |
| Thymeleaf | Java template engine for server-side rendering |
| Sequence | PostgreSQL auto-increment mechanism |
| CASCADE | Foreign key action to delete/update dependent records |
| RESTRICT | Foreign key action preventing deletion if dependent records exist |

---

## End of Document

Generated: December 3, 2025  
System: AppNana HR Management System v0.0.1-SNAPSHOT
