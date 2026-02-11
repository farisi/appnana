# ANALISIS STRUKTUR APPROVAL SYSTEM
## AppNana HR Management System

**Date:** December 11, 2025  
**Status:** ✅ READY FOR IMPLEMENTATION

---

## 📋 RINGKASAN EKSEKUTIF

Struktur approval system untuk leave request **SUDAH BAIK dan SIAP** untuk implementasi. Sistem menggunakan:
- ✅ Database schema yang lengkap dan properly migrated
- ✅ JPA entities dengan relationships yang benar
- ✅ Auto-trigger untuk membuat approval instance saat leave request dibuat
- ✅ Fleksibel untuk multi-level approval dengan delegasi

---

## 🏗️ ARSITEKTUR APPROVAL SYSTEM

### 1. Database Layer (PostgreSQL)

#### Migrasi Database (V12-V17)
```
V12: approval_flows, approval_steps, approval_instances, approval_histories (core)
V13: approval_actions (enum mapping)
V14: department_approvers, approval_delegates (department-based)
V15: ALTER approval_steps (add approver_id, delegate_id)
V16: TRIGGER auto_create_approval_instance (saat insert leave_request)
V17: approval_rules, approval_delegations (advanced flexible rules)
```

#### Tabel yang Sudah Ada

**1. approval_flows** (Workflow Template)
```sql
id (PK, auto-increment via seq)
flow_name VARCHAR(100) UNIQUE
entity_type VARCHAR(100) -- 'LEAVE_REQUEST', 'REIMBURSEMENT', dll
description TEXT
created_at TIMESTAMP
updated_at TIMESTAMP
```

**2. approval_steps** (Step dalam Workflow)
```sql
id (PK, auto-increment)
flow_id (FK → approval_flows) CASCADE
step_order INTEGER -- urutan step
role VARCHAR(100) -- 'MANAGER', 'GENERAL_MANAGER', dll
approver_id (FK → employees) SET NULL ⭐ ADDED V15
delegate_id (FK → employees) SET NULL ⭐ ADDED V15
description TEXT
created_at TIMESTAMP
updated_at TIMESTAMP
```

**3. approval_instances** (Instance Approval untuk tiap Request)
```sql
id (PK, auto-increment)
flow_id (FK → approval_flows) CASCADE
entity_id BIGINT -- ID dari LeaveRequest
current_step INTEGER -- tahap mana sekarang (1, 2, 3, ...)
status VARCHAR(20) -- 'IN_PROGRESS', 'APPROVED', 'REJECTED'
created_at TIMESTAMP
updated_at TIMESTAMP
```

**4. approval_histories** (Audit Trail)
```sql
id (PK, auto-increment)
instance_id (FK → approval_instances) CASCADE
step_order INT -- step ke berapa
assigned_approver_id BIGINT -- siapa yg seharusnya approve
actual_approver_id BIGINT NULL -- siapa yg benar approve (bisa delegate)
action VARCHAR(20) -- 'APPROVE', 'REJECT', 'RETURN'
note TEXT NULL -- alasan/komentar
responded_at TIMESTAMP -- kapan diapprove
created_at TIMESTAMP
updated_at TIMESTAMP
```

**5. approval_delegates** (Delegasi Sementara)
```sql
id (PK, auto-increment)
approver_id (FK → employees) CASCADE
delegate_id (FK → employees) CASCADE
start_date DATE
end_date DATE
is_active BOOLEAN
created_at TIMESTAMP
updated_at TIMESTAMP
```

**6. approval_rules** (Aturan Approval Fleksibel) - V17
```sql
id (PK, auto-increment)
department_id (FK → departments) NULL = semua dept
request_type VARCHAR(50) -- 'LEAVE', 'REIMBURSEMENT', dll
level INTEGER -- urutan approval (1, 2, 3, ...)
approver_id (FK → employees) RESTRICT
is_active BOOLEAN
valid_from DATE
valid_to DATE NULL = selamanya
created_at TIMESTAMP
updated_at TIMESTAMP
UNIQUE (department_id, request_type, level, valid_from)
```

---

## 📦 JPA Entities (Java Models)

### ApprovalFlow Entity ✅
```java
@Entity @Table(name = "approval_flows")
public class ApprovalFlow extends LargeEntity {
    @Column(nullable = false, unique = true)
    private String flowName;
    
    @Column(nullable = false)
    private String entityType; // 'LEAVE_REQUEST'
    
    private String description;
    
    @OneToMany(mappedBy = "flow", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    private List<ApprovalStep> steps;
}
```

**Status:** ✅ LENGKAP  
**Foreign Keys:** Belum ada (parent dalam relationship one-to-many)  
**Relationships:** 1:N → ApprovalStep (cascade)

---

### ApprovalStep Entity ✅
```java
@Entity @Table(name = "approval_steps")
public class ApprovalStep extends LargeEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flow_id", nullable = false)
    private ApprovalFlow flow;
    
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;
    
    @Column(nullable = false)
    private String role; // 'MANAGER', 'GENERAL_MANAGER'
    
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id", nullable = false)
    private Employee approver;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delegate_id")
    private Employee delegate; // nullable
}
```

**Status:** ✅ LENGKAP  
**Foreign Keys:**
- flow_id (NOT NULL) → approval_flows CASCADE
- approver_id (NOT NULL) → employees SET NULL
- delegate_id (NULL) → employees SET NULL
  
**Relationships:**
- N:1 ← ApprovalFlow
- N:1 ← Employee (approver)
- N:1 ← Employee (delegate)

---

### ApprovalInstance Entity ✅
```java
@Entity @Table(name = "approval_instances")
public class ApprovalInstance extends LargeEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flow_id", nullable = false)
    private ApprovalFlow flow;
    
    @Column(nullable = false)
    private Long entityId; // LeaveRequest.id
    
    @Column(nullable = false)
    private Integer currentStep;
    
    @Enumerated(EnumType.STRING)
    private ApprovalStatus status; // IN_PROGRESS, APPROVED, REJECTED
}
```

**Status:** ✅ LENGKAP  
**Foreign Keys:**
- flow_id (NOT NULL) → approval_flows CASCADE

**Relationships:**
- N:1 ← ApprovalFlow
- 1:N → ApprovalHistory (cascade)

**⭐ PENTING:** `entityId` menyimpan ID dari LeaveRequest yang sedang di-approve

---

### ApprovalHistory Entity ✅
```java
@Entity @Table(name = "approval_histories")
public class ApprovalHistory extends LargeEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instance_id", nullable = false)
    private ApprovalInstance instance;
    
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;
    
    @Column(name = "assigned_approver_id", nullable = false)
    private Long assignedApproverId;
    
    @Column(name = "actual_approver_id")
    private Long actualApproverId; // nullable, bisa delegate
    
    @Enumerated(EnumType.STRING)
    @Column(name = "action", length = 20, nullable = false)
    private ApprovalAction action; // APPROVE, REJECT, RETURN
    
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
    
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;
}
```

**Status:** ✅ LENGKAP  
**Foreign Keys:**
- instance_id (NOT NULL) → approval_instances CASCADE

**Relationships:**
- N:1 ← ApprovalInstance

**⭐ PENTING:**
- `assignedApproverId`: Approver yang ditunjuk di ApprovalStep
- `actualApproverId`: Approver yang benar-benar act (berbeda jika ada delegasi)
- Untuk tracking siapa approve dan siapa yang di-delegate-kan

---

## 🔄 WORKFLOW UNTUK LEAVE REQUEST

### Automatic Flow Saat Leave Request Dibuat

```
┌─────────────────────────────────────────────┐
│ 1. Employee submits leave request           │
│    INSERT INTO leave_requests               │
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 2. TRIGGER: trg_auto_create_approval_instance
│    (V16 migration)                          │
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 3. Auto-create ApprovalInstance             │
│    - Cari approval_flows WHERE              │
│      entity_type = 'LEAVE_REQUEST'          │
│    - Insert approval_instances:             │
│      * flow_id = from approval_flows        │
│      * entity_id = leave_request.id         │
│      * current_step = 1                     │
│      * status = 'IN_PROGRESS'               │
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 4. Ready untuk ApprovalStep 1               │
│    - Ambil ApprovalStep WHERE:              │
│      flow_id = instance.flow_id             │
│      step_order = 1                         │
│    - Approver = approver_id                 │
│    - Check if approver has delegate         │
│      (dari approval_delegates tabel)        │
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 5. Send notification to approver            │
│    (atau delegate jika ada active delegation)
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 6. Approver review & action                 │
│    - APPROVE → move to step 2 or DONE       │
│    - REJECT → mark as REJECTED              │
│    - RETURN → kembali ke employee           │
└────────────────┬────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────┐
│ 7. Record in ApprovalHistory                │
│    - stepOrder = 1                          │
│    - assignedApproverId = approver.id       │
│    - actualApproverId = who acted (approver │
│      or delegate)                           │
│    - action = APPROVE/REJECT/RETURN         │
│    - responded_at = now()                   │
└────────────────┬────────────────────────────┘
                 │
                 ▼
        [Continue or End]
```

---

## 🎯 CORE COMPONENTS YANG PERLU DIIMPLEMENTASIKAN

### 1️⃣ Repositories (Data Access Layer) ⚠️ NEED TO CREATE

```java
// Pastikan ada:
ApprovalFlowRepository extends JpaRepository<ApprovalFlow, Long> {
    ApprovalFlow findByEntityType(String entityType);
}

ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {
    List<ApprovalStep> findByFlowIdOrderByStepOrder(Long flowId);
    ApprovalStep findByFlowIdAndStepOrder(Long flowId, Integer stepOrder);
}

ApprovalInstanceRepository extends JpaRepository<ApprovalInstance, Long> {
    ApprovalInstance findByEntityId(Long entityId);
    List<ApprovalInstance> findByStatus(ApprovalStatus status);
}

ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {
    List<ApprovalHistory> findByInstanceId(Long instanceId);
}

ApprovalDelegateRepository extends JpaRepository<ApprovalDelegate, Long> {
    ApprovalDelegate findActiveDelegate(Long approverId, LocalDate date);
}

ApprovalRuleRepository extends JpaRepository<ApprovalRule, Long> {
    ApprovalRule findByDepartmentAndRequestTypeAndLevel(...);
}
```

### 2️⃣ Service Layer ⚠️ NEED TO CREATE

```java
@Service
public class ApprovalService {
    // Method untuk:
    // - Create approval flow untuk LEAVE_REQUEST
    // - Get current step dari approval instance
    // - Resolve actual approver (check delegation)
    // - Process approval action (APPROVE/REJECT/RETURN)
    // - Move to next step
    // - Complete approval
}

@Service
public class ApprovalDelegationService {
    // Method untuk:
    // - Find active delegate untuk approver pada date tertentu
    // - Check if delegation is active
}

@Service  
public class LeaveRequestApprovalService {
    // Method khusus untuk leave request approval flow
    // - Submit leave request + trigger approval
    // - Get pending approvals
    // - Approve/reject leave
}
```

### 3️⃣ Controller ⚠️ PARTIALLY EXISTS

```java
@RestController
@RequestMapping("/api/approval")
public class ApprovalController {
    // Ada: performAction()
    // Perlu ditambah:
    // - getApprovalInstance(entityId)
    // - getPendingApprovals(approverId)
    // - submitLeaveRequest() [di LeaveRequestController]
}
```

### 4️⃣ Event/Listener ⚠️ OPTIONAL

```java
// Untuk send notifikasi async
@Component
public class ApprovalEventListener {
    @EventListener
    public void onLeaveRequestSubmitted(LeaveRequestSubmittedEvent event) {
        // Send notifikasi ke approver
    }
}
```

---

## ✅ CHECKLIST STRUKTUR DATABASE

- ✅ `approval_flows` table dengan `entity_type`
- ✅ `approval_steps` table dengan `approver_id`, `delegate_id`
- ✅ `approval_instances` table dengan `entityId`, `current_step`, `status`
- ✅ `approval_histories` table dengan `assigned_approver_id`, `actual_approver_id`, `action`
- ✅ `approval_delegates` table untuk delegasi sementara
- ✅ `approval_rules` table untuk flexible rules (V17)
- ✅ Foreign key constraints dengan proper CASCADE/SET NULL
- ✅ Auto-trigger `trg_auto_create_approval_instance` untuk insert leave_requests

---

## ✅ CHECKLIST STRUKTUR JPA

### ApprovalFlow
- ✅ Entity class dengan @Entity @Table
- ✅ flowName (unique)
- ✅ entityType (NOT NULL)
- ✅ description
- ✅ OneToMany relationship ke ApprovalStep (cascade)

### ApprovalStep
- ✅ Entity class dengan @Entity @Table
- ✅ ManyToOne relationship ke ApprovalFlow (NOT NULL)
- ✅ stepOrder (NOT NULL)
- ✅ role (NOT NULL)
- ✅ ManyToOne relationship ke Employee approver (NOT NULL)
- ✅ ManyToOne relationship ke Employee delegate (NULLABLE)
- ✅ description

### ApprovalInstance
- ✅ Entity class dengan @Entity @Table
- ✅ ManyToOne relationship ke ApprovalFlow (NOT NULL)
- ✅ entityId (NOT NULL) - untuk track LeaveRequest.id
- ✅ currentStep (NOT NULL)
- ✅ status (ApprovalStatus enum)

### ApprovalHistory
- ✅ Entity class dengan @Entity @Table
- ✅ ManyToOne relationship ke ApprovalInstance (NOT NULL, CASCADE)
- ✅ stepOrder (NOT NULL)
- ✅ assignedApproverId (NOT NULL)
- ✅ actualApproverId (NULLABLE)
- ✅ action (ApprovalAction enum)
- ✅ note (TEXT)
- ✅ respondedAt (timestamp)

---

## 🚀 STEP-BY-STEP IMPLEMENTASI UNTUK LEAVE REQUEST APPROVAL

### Phase 1: Repository Layer
1. Create `ApprovalFlowRepository`
2. Create `ApprovalStepRepository`
3. Create `ApprovalInstanceRepository`
4. Create `ApprovalHistoryRepository`
5. Create `ApprovalDelegateRepository`

### Phase 2: Service Layer
1. Create `ApprovalService` dengan methods:
   - `resolveApprover(approverId, date)` → check delegation
   - `processApprovalAction(instanceId, approverId, action, note)`
   - `moveToNextStep(instanceId)`
   - `completeApproval(instanceId)`
   
2. Create `LeaveRequestApprovalService` yang handle:
   - Submit leave request (auto-trigger akan create instance)
   - Get pending approvals untuk approver
   - Approve/reject/return leave request

### Phase 3: Controller Update
1. Update `LeaveRequestController`:
   - POST `/api/leave-requests` → submit dengan auto-approval trigger
   - GET `/api/leave-requests/{id}/approval-status` → check status

2. Update `ApprovalController`:
   - GET `/api/approval/pending` → list pending approvals
   - POST `/api/approval/{instanceId}/action` → approve/reject/return

### Phase 4: Testing
1. Unit test untuk repository queries
2. Integration test untuk approval flow
3. Test delegation resolution
4. Test multi-level approval

---

## 📊 DATA FLOW EXAMPLE: Leave Request dengan 2-Level Approval

```
Scenario: Employee A (Dept: IT) submit leave request

1. POST /api/leave-requests
   Body: { employeeId: 1, startDate: '2025-12-20', endDate: '2025-12-25', ... }
   
2. Backend:
   - Create LeaveRequest record (id = 100)
   - TRIGGER auto-create ApprovalInstance:
     * flow_id = 1 (from approval_flows WHERE entity_type='LEAVE_REQUEST')
     * entity_id = 100
     * current_step = 1
     * status = 'IN_PROGRESS'
   
3. Find ApprovalStep WHERE flow_id=1 AND step_order=1
   Result: Manager (Employee ID: 5) with delegate_id = null
   
4. Check ApprovalDelegate WHERE approver_id=5 AND date='2025-12-20'
   Result: Active delegate to Employee ID: 7
   
5. Send notification to Employee ID: 7 (delegate)

6. Employee 7 (Delegate) reviews:
   - Approve → INSERT ApprovalHistory (stepOrder=1, assigned=5, actual=7, action='APPROVE')
   - currentStep = 2 in ApprovalInstance
   
7. Find ApprovalStep WHERE flow_id=1 AND step_order=2
   Result: General Manager (Employee ID: 10) with delegate_id = null
   
8. Send notification to Employee ID: 10
   
9. Employee 10 (General Manager) reviews:
   - Approve → INSERT ApprovalHistory (stepOrder=2, assigned=10, actual=10, action='APPROVE')
   - Status = 'APPROVED' in ApprovalInstance
   - LeaveRequest.status = APPROVED
   
10. Employee A notification: Leave request APPROVED
```

---

## ⚠️ POTENTIAL ISSUES & SOLUTIONS

### Issue 1: Approver_id column sudah ada di approval_steps?
**Status:** ✅ YES, V15 migration menambahkan
- `approver_id` BIGINT foreign key ke employees
- `delegate_id` BIGINT nullable foreign key ke employees

### Issue 2: Siapa approval approver klo tidak dikonfigurasi di approval_steps?
**Solution:** Gunakan `approval_rules` table (V17):
```
approval_rules:
- department_id = 1 (IT)
- request_type = 'LEAVE'
- level = 1
- approver_id = 5 (Manager)
```

### Issue 3: Bagaimana track siapa approve vs siapa delegate-nya?
**Solution:** `ApprovalHistory` punya 2 fields:
- `assigned_approver_id` = siapa seharusnya approve (dari ApprovalStep)
- `actual_approver_id` = siapa yang benar approve (bisa delegated)

### Issue 4: Bagaimana saat approver tidak ada?
**Solution:**
1. Check `ApprovalDelegate` untuk active delegation
2. Jika ada, gunakan delegate_id
3. Jika tidak ada, escalate atau wait

---

## 📝 SUMMARY

| Aspek | Status | Detail |
|-------|--------|--------|
| **Database Schema** | ✅ LENGKAP | V12-V17 migrations sudah ada |
| **JPA Entities** | ✅ LENGKAP | ApprovalFlow, ApprovalStep, ApprovalInstance, ApprovalHistory |
| **Relationships** | ✅ BAIK | Proper foreign keys & cascade rules |
| **Auto-trigger** | ✅ READY | V16 auto-create instance saat insert leave_requests |
| **Repositories** | ⚠️ PARTIAL | ApprovalActionService ada, perlu repository layers |
| **Services** | ⚠️ PARTIAL | ApprovalActionService ada, perlu expand |
| **Controllers** | ⚠️ PARTIAL | ApprovalController ada, perlu expand |
| **Delegasi** | ✅ READY | approval_delegates table & logic ada |
| **Multi-level** | ✅ READY | Bisa support N-level approval via step_order |
| **Audit Trail** | ✅ READY | approval_histories dengan assigned vs actual approver |

---

## 🎯 REKOMENDASI

**GREEN LIGHT untuk implementasi leave request approval:**

✅ Database structure sudah matang  
✅ JPA entities sudah proper  
✅ Auto-trigger untuk instance creation sudah ada  
✅ Delegation system sudah siap  
✅ Audit trail sudah lengkap  

**Yang perlu dikerjakan:**
1. Expand ApprovalActionService dengan full business logic
2. Create/update repositories untuk queries yang needed
3. Create LeaveRequestApprovalService
4. Update controllers untuk endpoint yang lengkap
5. Create event listeners untuk notification

---

**Document Version:** 1.0  
**Status:** ✅ READY FOR IMPLEMENTATION  
**Next Step:** Start Phase 1 (Repository Layer)
