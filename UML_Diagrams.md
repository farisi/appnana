# UML DIAGRAMS

## AppNana HR Management System

**Version:** 1.0  
**Date:** December 3, 2025  
**Status:** UPDATED ✅

---

## TABLE OF CONTENTS

1. [Class Diagram](#class-diagram)
2. [Sequence Diagrams](#sequence-diagrams)
3. [State Diagrams](#state-diagrams)
4. [Activity Diagrams](#activity-diagrams)
5. [Component Diagram](#component-diagram)
6. [Design Patterns](#design-patterns)

---

## CLASS DIAGRAM

### Core Domain Model

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                    APPNANA CLASS DIAGRAM - DOMAIN MODEL                │
└─────────────────────────────────────────────────────────────────────────┘

                            ┌──────────────────────┐
                            │      User            │
                            ├──────────────────────┤
                            │ - id: Long           │
                            │ - email: String      │
                            │ - password: String   │
                            │ - enabled: Boolean   │
                            ├──────────────────────┤
                            │ + login()            │
                            │ + logout()           │
                            │ + changePassword()   │
                            │ + getPermissions()   │
                            │ + getGroups()        │
                            └──────────┬───────────┘
                                       │
                    ┌──────────────────┼──────────────────┐
                    │ (has)            │                  │ (has 1)
                    │                  │                  │
                    ▼                  ▼                  ▼
        ┌────────────────────┐  ┌──────────────┐  ┌──────────────────┐
        │  Group             │  │ Employee     │  │ ApprovalDelegate │
        ├────────────────────┤  ├──────────────┤  ├──────────────────┤
        │ - id: Long         │  │ - id: Long   │  │ - id: Long       │
        │ - name: String     │  │ - fullName   │  │ - fromUser       │
        ├────────────────────┤  │ - nik        │  │ - toUser         │
        │ + addPermission()  │  │ - dept       │  │ - startDate      │
        │ + removePermission│  │ - position   │  │ - endDate        │
        │ + getPermissions() │  ├──────────────┤  │ - status         │
        └────────────────────┘  │ + getDept()  │  ├──────────────────┤
                 │              │ + getPos()   │  │ + isActive()     │
                 │              │ + getContracts
                 │              │ + getAttendance()
        ┌────────▼──────────┐  │ + getLeaveRequests()
        │  Permission       │  └──────┬───────────┘
        ├──────────────────┤         │
        │ - id: Long       │         ├─────────────────┐
        │ - name: String   │         │                 │
        ├──────────────────┤         ▼                 ▼
        │ + hasAccess()    │  ┌─────────────┐  ┌──────────────┐
        └──────────────────┘  │ Department  │  │ Position     │
                              ├─────────────┤  ├──────────────┤
                              │ - id        │  │ - id         │
                              │ - name      │  │ - name       │
                              │ - manager   │  │ - description
                              ├─────────────┤  └──────────────┘
                              │ + getManager()
                              │ + getEmployees()
                              └─────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                    APPROVAL WORKFLOW CLASSES                            │
└─────────────────────────────────────────────────────────────────────────┘

    ┌──────────────────────────────────────────┐
    │          ApprovalFlow                    │
    ├──────────────────────────────────────────┤
    │ - id: Long                               │
    │ - flowName: String                       │
    │ - entityType: String                     │
    │ - description: String                    │
    │ - steps: List<ApprovalStep>              │
    ├──────────────────────────────────────────┤
    │ + getId(): Long                          │
    │ + getSteps(): List<ApprovalStep>         │
    │ + createInstance(): ApprovalInstance     │
    └────────────┬─────────────────────────────┘
                 │ (1:N)
                 ▼
    ┌──────────────────────────────────────────┐
    │        ApprovalStep                      │
    ├──────────────────────────────────────────┤
    │ - id: Long                               │
    │ - flow: ApprovalFlow                     │
    │ - stepOrder: Integer                     │
    │ - role: String (e.g., "MANAGER")         │
    │ - approver: Employee                     │
    │ - delegate: Employee (optional)          │
    │ - description: String                    │
    ├──────────────────────────────────────────┤
    │ + canApprove(): Boolean                  │
    │ + approve(): void                        │
    │ + reject(): void                         │
    │ + return(): void                         │
    └────────────┬─────────────────────────────┘
                 │ (1:N)
                 ▼
    ┌──────────────────────────────────────────┐
    │      ApprovalHistory                     │
    ├──────────────────────────────────────────┤
    │ - id: Long                               │
    │ - instance: ApprovalInstance             │
    │ - stepOrder: Integer                     │
    │ - assignedApproverId: Long               │
    │ - actualApproverId: Long                 │
    │ - action: ApprovalAction (enum)          │
    │ - note: String                           │
    │ - respondedAt: LocalDateTime             │
    ├──────────────────────────────────────────┤
    │ + getActionType(): ApprovalAction        │
    │ + getApprover(): Employee                │
    │ + getTimestamp(): LocalDateTime          │
    └──────────────────────────────────────────┘

    ┌──────────────────────────────────────────┐
    │    ApprovalInstance                      │
    ├──────────────────────────────────────────┤
    │ - id: Long                               │
    │ - flow: ApprovalFlow                     │
    │ - entityId: Long                         │
    │ - currentStep: Integer                   │
    │ - status: ApprovalStatus (enum)          │
    │ - histories: List<ApprovalHistory>       │
    ├──────────────────────────────────────────┤
    │ + moveToNextStep(): void                 │
    │ + complete(): void                       │
    │ + isCompleted(): Boolean                 │
    │ + getProgress(): Integer                 │
    │ + getApprovalHistory(): List<History>    │
    └──────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                         ENUMERATIONS                                    │
└─────────────────────────────────────────────────────────────────────────┘

    ┌──────────────────────────┐
    │ <<enum>>                 │
    │ ApprovalAction           │
    ├──────────────────────────┤
    │ APPROVE                  │
    │ REJECT                   │
    │ RETURN                   │
    └──────────────────────────┘

    ┌──────────────────────────┐
    │ <<enum>>                 │
    │ ApprovalStatus           │
    ├──────────────────────────┤
    │ PENDING                  │
    │ APPROVED                 │
    │ REJECTED                 │
    └──────────────────────────┘

    ┌──────────────────────────┐
    │ <<enum>>                 │
    │ ContractType             │
    ├──────────────────────────┤
    │ PERMANENT                │
    │ CONTRACT                 │
    │ INTERNSHIP               │
    │ FREELANCE                │
    └──────────────────────────┘
```

---

## SEQUENCE DIAGRAMS

### Leave Request Approval with Delegation

```text
┌─────────────────────────────────────────────────────────────────────────┐
│           LEAVE REQUEST APPROVAL SEQUENCE WITH DELEGATION              │
└─────────────────────────────────────────────────────────────────────────┘

Employee        System           ApprovalFlow        Manager          Delegate
    │              │                  │                │                 │
    │─ Submit ────>│                  │                │                 │
    │   Leave      │                  │                │                 │
    │              │                  │                │                 │
    │         ┌────────────────────┐  │                │                 │
    │         │ Validate &         │  │                │                 │
    │         │ Create Instance    │  │                │                 │
    │         └────────────────────┘  │                │                 │
    │              │                  │                │                 │
    │              │─ Check Delegation─────────────┐  │                 │
    │              │                  │            │  │                 │
    │              │               Delegation Active   │                 │
    │              │                  │            │  │                 │
    │              │◄─────────────────────────────┘  │                 │
    │              │                  │                │                 │
    │              │─────────────────────────────────────────────────>│
    │              │     Send Notification to Delegate                 │
    │              │                  │                │                 │
    │              │                  │                │   Review &      │
    │              │                  │                │   Decide        │
    │              │                  │                │                 │
    │              │◄─────────────────────────────────────────────────┤
    │              │                  │                │  (action)       │
    │              │                  │                                  │
    │         ┌────────────────────┐  │                                  │
    │         │ Record in          │  │                                  │
    │         │ APPROVAL_HISTORIES │  │                                  │
    │         │ (assigned vs       │  │                                  │
    │         │  actual approver)  │  │                                  │
    │         └────────────────────┘  │                                  │
    │              │                  │                                  │
    │         [If APPROVED]           │                                  │
    │         ┌────────────────────┐  │                                  │
    │         │ Update Leave       │  │                                  │
    │         │ Balance            │  │                                  │
    │         └────────────────────┘  │                                  │
    │              │                  │                                  │
    │<─ Approved ─┤                  │                                  │
    │              │                  │                                  │
```

---

## STATE DIAGRAMS

### Approval Instance State Machine

```text
┌─────────────────────────────────────────────────────────────────────────┐
│            APPROVAL INSTANCE STATE MACHINE                             │
└─────────────────────────────────────────────────────────────────────────┘

                        ┌──────────────┐
                        │   CREATED    │
                        └──────┬───────┘
                               │
                  initialize()
                               ▼
                        ┌──────────────┐
                        │   PENDING    │◄──────────────┐
                        │ (Step 1 of N)└─┐             │
                        └────────────────┼─────────────┤
                              │         │  (RETURN)   │
                ┌─────────────┴──────────┤             │
                │                 │      └─────────────┘
         APPROVE│      REJECT     │
                │                 │
                ▼                 ▼
        ┌──────────────┐  ┌─────────────┐
        │IN_PROGRESS   │  │  REJECTED   │
        │(Step 2+ of N)│  │ (Terminal)  │
        └──────┬───────┘  └─────────────┘
               │
        ┌──────┴──────────┐
        │ (More Steps)    │ (Last Step)
        ├─────────────────┤
        │                 │
        ▼                 ▼
   ┌─────────┐      ┌──────────┐
   │ PENDING │      │ APPROVED │
   └─────────┘      └──────────┘
   (continue)      (Terminal)
```

---

## ACTIVITY DIAGRAMS

### Leave Request Processing Flow

```text
┌─────────────────────────────────────────────────────────────────────────┐
│            LEAVE REQUEST PROCESSING ACTIVITY DIAGRAM                   │
└─────────────────────────────────────────────────────────────────────────┘

                        START
                          │
                          ▼
                ┌───────────────────┐
                │  Employee submits │
                │  leave request    │
                └─────────┬─────────┘
                          │
                          ▼
                ┌───────────────────┐
                │ Validate dates    │
                │ (start ≤ end)     │
                └────────┬──────────┘
                         │
                    ┌────┴────┐
                    │         │
                  NO│         │YES
                    │         │
               ┌────▼──┐ ┌───▼─────────────┐
               │ ERROR │ │Check balance    │
               │Return │ └───┬─────────────┘
               │       │     │
               └───┬───┘ ┌───┴────┐
                   │    │        │
                   │  NO│        │YES
                   │    │        │
                   │ ┌──▼─┐ ┌───▼──────────────┐
                   │ │ERROR   Create Approval │
                   │ │Return  Instance        │
                   │ └──┬──┘ │Workflow routing │
                   │    │    └───┬────────────┘
                   │    │        │
                   │    │        ▼
                   │    │  ┌──────────────┐
                   │    │  │Route to      │
                   │    │  │Approver      │
                   │    │  │(Step 1)      │
                   │    │  └───┬──────────┘
                   │    │      │
                   │    │      ▼
                   │    │  ┌──────────────┐
                   │    │  │Approver      │
                   │    │  │Reviews       │
                   │    │  └────┬─────────┘
                   │    │       │
                   │    │  ┌────┴────┬─────┐
                   │    │  │         │     │
                   │    │APPROVE  REJECT RETURN
                   │    │  │         │     │
                   │    ▼  ▼         │     │
                   │  ┌────────┐  ┌──▼─┐  ┌──▼──┐
                   │  │Approve │  │REJECT  RETURN
                   │  │Balance │  │(END)   to
                   │  └───┬────┘  │       Employee
                   │      │       └───┬──┘
                   │      │           │
                   │      │ ┌─────────┘
                   │      │ │
                   │      ▼ ▼
                   │  ┌──────────────┐
                   │  │Employee can  │
                   │  │take leave    │
                   │  └──────┬───────┘
                   │         │
                   │         ▼
                   │      END
                   │
                   └────────────>

    [Multi-level approvals: Repeat approval step for each level]
```

---

## COMPONENT DIAGRAM

### System Architecture Components

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                    APPNANA COMPONENT ARCHITECTURE                      │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────┐
    │        Presentation Tier                │
    ├─────────────────────────────────────────┤
    │  - Thymeleaf Templates                  │
    │  - Web Controllers                      │
    │  - Static Resources (CSS, JS)           │
    │  - Spring Security Integration          │
    └────────────┬────────────────────────────┘
                 │ HTTP/HTTPS
                 ▼
    ┌─────────────────────────────────────────┐
    │      Application Tier                   │
    ├─────────────────────────────────────────┤
    │  Controllers                            │
    │  - EmployeeController                   │
    │  - LeaveRequestController               │
    │  - OvertimeController                   │
    │  - ApprovalController                   │
    │  - AttendanceController                 │
    │                                         │
    │  Services (Business Logic)              │
    │  - EmployeeService                      │
    │  - LeaveRequestService                  │
    │  - ApprovalService                      │
    │  - ApprovalDelegationService            │
    │  - AttendanceService                    │
    │  - OvertimeService                      │
    │                                         │
    │  Repositories (Data Access)             │
    │  - EmployeeRepository                   │
    │  - LeaveRequestRepository               │
    │  - ApprovalInstanceRepository           │
    │  - ApprovalHistoryRepository            │
    │  - ApprovalDelegateRepository           │
    │                                         │
    │  Components                             │
    │  - Spring Security Configuration        │
    │  - Exception Handler                    │
    │  - Data Validator                       │
    └────────────┬────────────────────────────┘
                 │ JPA/JOOQ Queries
                 ▼
    ┌─────────────────────────────────────────┐
    │      Data Access Tier                   │
    ├─────────────────────────────────────────┤
    │  - Connection Pool (HikariCP)           │
    │  - Hibernate Session Factory            │
    │  - JOOQ DSL Context                     │
    │  - Transaction Manager                  │
    └────────────┬────────────────────────────┘
                 │ SQL
                 ▼
    ┌─────────────────────────────────────────┐
    │     PostgreSQL Database                 │
    ├─────────────────────────────────────────┤
    │  - 17 Tables with relationships         │
    │  - Sequences for ID generation          │
    │  - Constraints (FK, CHECK, UNIQUE)      │
    │  - Indexes for performance              │
    └─────────────────────────────────────────┘
```

---

## DESIGN PATTERNS

### Patterns Used

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                     DESIGN PATTERNS IN APPNANA                         │
└─────────────────────────────────────────────────────────────────────────┘

1. REPOSITORY PATTERN
   ├─ Abstraction layer for data access
   ├─ JpaRepository for CRUD operations
   ├─ Custom query methods for business needs
   └─ Easy switching between data sources

2. SERVICE LAYER PATTERN
   ├─ Encapsulates business logic
   ├─ @Service annotated components
   ├─ Separation of concerns
   └─ Reusable business operations

3. DEPENDENCY INJECTION PATTERN
   ├─ Spring manages object creation
   ├─ @Autowired constructor injection
   ├─ Loose coupling between components
   └─ Easier testing and configuration

4. STRATEGY PATTERN
   ├─ Different approval strategies
   ├─ Different leave calculation strategies
   ├─ Flexible workflow configuration
   └─ Runtime strategy selection

5. OBSERVER PATTERN (Spring Events)
   ├─ Approval notifications
   ├─ Leave request events
   ├─ Async processing
   └─ Loose coupling of event handlers

6. FACTORY PATTERN
   ├─ ApprovalInstanceFactory
   ├─ UserDetailsFactory
   └─ Encapsulated object creation

7. TEMPLATE METHOD PATTERN
   ├─ Base service classes
   ├─ ApprovalService workflow template
   ├─ Specific implementations override methods
   └─ Consistent processing flow

8. STATE PATTERN
   ├─ ApprovalStatus enum
   ├─ LeaveRequestStatus enum
   ├─ Approval instance state transitions
   └─ Prevents invalid state changes

9. DATA TRANSFER OBJECT (DTO) PATTERN
   ├─ EmployeeDto
   ├─ LeaveRequestDto
   ├─ ApprovalInstanceDto
   └─ Decouples entities from presentation

10. DECORATOR PATTERN
    ├─ Spring Security filters
    ├─ Custom validators
    ├─ Dynamic behavior composition
    └─ Flexible responsibility addition
```

---

**Document:** UML Diagrams  
**System:** AppNana HR Management System v0.0.1  
**Status:** UPDATED ✅  
**Last Updated:** December 3, 2025
