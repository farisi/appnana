# Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    %% User & Auth
    User {
        Long id PK
        String email
        String name
        String password
        LocalDate expiredAt
    }
    Group {
        Integer id PK
        String name
        String displayName
        String description
    }
    Role {
        Long id PK
        String permission
        String displayName
    }

    %% Employee & Organization
    Employee {
        Long id PK
        String fullname
        String nik
        String sex
        String employeeStatus
        String email
        String phone
        Long user_id FK
        Long department_id FK
        Long position_id FK
    }
    Department {
        Long id PK
        String name
        String description
        Long head_employee_id FK
    }
    Position {
        Long id PK
        String name
    }
    Contract {
        Long id PK
        LocalDate startDate
        LocalDate endDate
        Long employee_id FK
    }

    %% HR Records
    Attendance {
        Long id PK
        LocalDate date
        Long employee_id FK
    }
    LeaveBalance {
        Long id PK
        Integer fiscalYear
        Long employee_id FK
    }
    LeaveRequest {
        Long id PK
        LocalDate startDate
        LocalDate endDate
        String leaveType
        String status
        Long employee_id FK
    }
    Overtime {
        Long id PK
        LocalDate date
        Long employee_id FK
    }

    %% Approval System
    ApprovalFlow {
        Long id PK
        String flowName
        String entityType
    }
    ApprovalStep {
        Long id PK
        Integer stepOrder
        Long flow_id FK
        String role
    }
    ApprovalInstance {
        Long id PK
        Long entityId
        String entityType
        Integer currentStep
        String status
        Long flow_id FK
        Long applicant_id FK
    }
    ApprovalHistory {
        Long id PK
        Integer stepOrder
        String action
        Long instance_id FK
        Long assigned_approver_id FK
    }

    %% Relationships
    User }|--|| Group : "belongs to"
    User }|--|{ Role : "has permissions"
    User ||--|| Employee : "profile"
    Group }|--|{ Role : "has permissions"

    Department }|--|| Employee : "head"
    Employee }|--|| Department : "works in"
    Employee }|--|| Position : "holds"
    Employee ||--|{ Contract : "has"
    Employee ||--|{ Attendance : "records"
    Employee ||--|{ LeaveBalance : "has"
    Employee ||--|{ LeaveRequest : "requests"
    Employee ||--|{ Overtime : "performs"
    
    ApprovalFlow ||--|{ ApprovalStep : "defines"
    ApprovalFlow ||--|{ ApprovalInstance : "instantiates"
    ApprovalInstance ||--|{ ApprovalHistory : "logs"
    ApprovalInstance }|--|| Employee : "requested by"
    
```
