# 📋 APPROVAL SYSTEM TEST GUIDE - AppNana HR

**Document Version:** 1.0  
**Created:** December 13, 2025  
**Purpose:** Contoh data dan skenario ujicoba untuk Approval System

---

## 📑 TABLE OF CONTENTS

1. [Skenario 1: Setup Approval Flow](#skenario-1-setup-approval-flow)
2. [Skenario 2: User Submit Leave Request](#skenario-2-user-submit-leave-request)
3. [Skenario 3: Approval Workflow Execution](#skenario-3-approval-workflow-execution)
4. [Skenario 4: Delegation](#skenario-4-delegation)
5. [SQL Test Data](#sql-test-data)
6. [Java Code Examples](#java-code-examples)

---

## 🎯 SKENARIO 1: SETUP APPROVAL FLOW

### Tujuan

Mendefinisikan approval workflow template untuk Leave Request

### Data Setup

#### 1. Create Approval Flow

```json
POST /api/approval-flows
{
  "flowName": "LEAVE_REQUEST_APPROVAL",
  "entityType": "LEAVE_REQUEST",
  "description": "Approval workflow untuk leave request dengan 3 tahap: Manager → HR → Director"
}
```

**Expected Response:**

```json
{
  "id": 1,
  "flowName": "LEAVE_REQUEST_APPROVAL",
  "entityType": "LEAVE_REQUEST",
  "description": "Approval workflow untuk leave request dengan 3 tahap: Manager → HR → Director",
  "createdAt": "2025-12-13T10:00:00",
  "steps": []
}
```

#### 2. Create Approval Steps

**Step 1: Manager Review**

```json
POST /api/approval-flows/1/steps
{
  "stepOrder": 1,
  "role": "MANAGER",
  "description": "Manager langsung mereview dan approve/reject leave request karyawan",
  "approverId": 5,
  "delegateId": null
}
```

**Step 2: HR Review**

```json
POST /api/approval-flows/1/steps
{
  "stepOrder": 2,
  "role": "HR",
  "description": "HR memverifikasi leave balance dan kebijakan cuti",
  "approverId": 8,
  "delegateId": null
}
```

**Step 3: Director Approval**

```json
POST /api/approval-flows/1/steps
{
  "stepOrder": 3,
  "role": "DIRECTOR",
  "description": "Director memberikan approval final",
  "approverId": 2,
  "delegateId": null
}
```

### Database State After Setup

**approval_flows table:**

```
id | flow_name                | entity_type    | description
---+------------------------+-----------------+--------------------------------------------------
1  | LEAVE_REQUEST_APPROVAL  | LEAVE_REQUEST   | Approval workflow untuk leave request dengan...
```

**approval_steps table:**

```
id | flow_id | step_order | role      | approver_id | delegate_id | description
---+---------+------------+-----------+-------------+-------------+--------------------------------------------------
1  | 1       | 1          | MANAGER   | 5           | NULL        | Manager langsung mereview...
2  | 1       | 2          | HR        | 8           | NULL        | HR memverifikasi leave balance...
3  | 1       | 3          | DIRECTOR  | 2           | NULL        | Director memberikan approval final
```

---

## 👤 EMPLOYEE DATA (untuk referensi)

```
id | full_name           | nik       | department_id | position_id | email
---+---------------------+-----------+---------------+-------------+------------------
1  | Budi Santoso        | 123456789 | 1 (IT)        | 1 (Staff)   | budi@company.com
2  | Siti Wahyuni        | 987654321 | 1 (IT)        | 3 (Director)| siti@company.com
3  | Ahmad Ridho         | 234567890 | 1 (IT)        | 2 (Manager) | ahmad@company.com
4  | Eka Putri           | 345678901 | 2 (HR)        | 2 (Manager) | eka@company.com
5  | Roni Wijaya         | 456789012 | 1 (IT)        | 2 (Manager) | roni@company.com
6  | Lisa Susanti        | 567890123 | 1 (IT)        | 1 (Staff)   | lisa@company.com
7  | Hendra Kusuma       | 678901234 | 1 (IT)        | 1 (Staff)   | hendra@company.com
8  | Maya Sari           | 789012345 | 2 (HR)        | 2 (Manager) | maya@company.com
9  | Bambang Irawan      | 890123456 | 1 (IT)        | 1 (Staff)   | bambang@company.com
```

---

## 📝 SKENARIO 2: USER SUBMIT LEAVE REQUEST

### Timeline: 2025-12-13

### Skenario: Budi (Staff IT) submit leave request untuk liburan akhir tahun

#### 1. Budi Login & Access Leave Request Form

```
User: budi@company.com
Employee ID: 1
Department: IT
Position: Staff
Manager: Roni Wijaya (ID: 5)
```

#### 2. Submit Leave Request

**Frontend Form:**

```
Employee: Budi Santoso
Start Date: 2025-12-20
End Date: 2025-12-27
Leave Type: ANNUAL_LEAVE
```

**Backend POST Request:**

```json
POST /leaves/request
{
  "employeeId": 1,
  "startDate": "2025-12-20",
  "endDate": "2025-12-27",
  "leaveType": "ANNUAL_LEAVE"
}
```

#### 3. Leave Request Created

**Result in leave_requests table:**

```
id | employee_id | start_date | end_date   | total_days | leave_type    | status
---+-------------+------------+------------+------------+---------------+----------
1  | 1           | 2025-12-20 | 2025-12-27 | 8          | ANNUAL_LEAVE  | IN_PROGRESS
```

---

## 🔄 SKENARIO 3: APPROVAL WORKFLOW EXECUTION

### Timeline: Automatic Approval Flow Triggered

#### Step 0: Approval Instance Created (AUTO via Trigger)

**When:** Leave Request created  
**What:** ApprovalInstance otomatis dibuat untuk track approval progress

```sql
-- Trigger executed automatically
INSERT INTO approval_instances (flow_id, entity_id, current_step, status)
VALUES (1, 1, 1, 'IN_PROGRESS');
```

**approval_instances table:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
1  | 1       | 1        | 1             | IN_PROGRESS
```

**Meaning:** Leave Request #1 sedang menunggu approval di Step 1 (Manager review)

---

#### ⏳ STEP 1: MANAGER REVIEW (Roni Wijaya)

**Timeline:** 2025-12-13 14:00

**Manager Notification:**

```
From: Approval System
To: roni@company.com (Manager)
Subject: New Leave Request to Review
Body: Budi Santoso submitted leave request for 2025-12-20 to 2025-12-27 (8 days)
Action Required: Approve or Reject
```

##### Option A: Manager APPROVES

**Frontend Form Manager:**

```
Employee: Budi Santoso
Duration: 2025-12-20 to 2025-12-27 (8 days)
Action: APPROVE
Comments: OK, sesuai rencana tim.
```

**Backend POST:**

```json
POST /approvals/action
{
  "instanceId": 1,
  "stepOrder": 1,
  "assignedApproverId": 5,
  "actualApproverId": 5,
  "action": "APPROVED",
  "note": "OK, sesuai rencana tim."
}
```

**Database Updates:**

**approval_histories - Record Step 1 Action:**

```
id | instance_id | step_order | assigned_approver_id | actual_approver_id | action    | note                  | responded_at
---+-------------+------------+----------------------+--------------------+-----------+-----------------------+-------------------
1  | 1           | 1          | 5                    | 5                  | APPROVED  | OK, sesuai rencana tim | 2025-12-13 14:00:00
```

**approval_instances - Move to Next Step:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
1  | 1       | 1        | 2             | IN_PROGRESS
```

**Meaning:** Sekarang menunggu approval Step 2 (HR)

---

#### ⏳ STEP 2: HR REVIEW (Maya Sari)

**Timeline:** 2025-12-13 15:30

**HR Notification:**

```
From: Approval System
To: maya@company.com (HR Manager)
Subject: Leave Request Requires HR Verification
Body: Budi Santoso leave request:
  - Period: 2025-12-20 to 2025-12-27
  - Duration: 8 days
  - Manager Approval: ✅ APPROVED (Roni Wijaya)
  - Leave Balance Check: Required
Action Required: Verify leave balance and approve
```

**HR Check:**

- Cek leave balance Budi: Available 12 days, Request 8 days ✅ OK
- Cek conflict: No conflicts
- Decision: APPROVE

**Backend POST:**

```json
POST /approvals/action
{
  "instanceId": 1,
  "stepOrder": 2,
  "assignedApproverId": 8,
  "actualApproverId": 8,
  "action": "APPROVED",
  "note": "Leave balance OK. No conflicts. Approved."
}
```

**Database Updates:**

**approval_histories - Add Step 2 Record:**

```
id | instance_id | step_order | assigned_approver_id | actual_approver_id | action    | note                          | responded_at
---+-------------+------------+----------------------+--------------------+-----------+-------------------------------+-------------------
1  | 1           | 1          | 5                    | 5                  | APPROVED  | OK, sesuai rencana tim        | 2025-12-13 14:00:00
2  | 1           | 2          | 8                    | 8                  | APPROVED  | Leave balance OK. No conflicts| 2025-12-13 15:30:00
```

**approval_instances - Move to Final Step:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
1  | 1       | 1        | 3             | IN_PROGRESS
```

---

#### ⏳ STEP 3: DIRECTOR APPROVAL (Siti Wahyuni)

**Timeline:** 2025-12-13 16:45

**Director Notification:**

```
From: Approval System
To: siti@company.com (Director)
Subject: Final Leave Request Approval Required
Body: Budi Santoso final approval:
  - Period: 2025-12-20 to 2025-12-27 (8 days)
  - Manager: ✅ APPROVED (Roni Wijaya)
  - HR: ✅ APPROVED (Maya Sari)
Action Required: Final approval decision
```

**Director Decision:** APPROVE (final approval)

**Backend POST:**

```json
POST /approvals/action
{
  "instanceId": 1,
  "stepOrder": 3,
  "assignedApproverId": 2,
  "actualApproverId": 2,
  "action": "APPROVED",
  "note": "Approved. Enjoy your leave."
}
```

**Database Updates:**

**approval_histories - Add Step 3 Record:**

```
id | instance_id | step_order | assigned_approver_id | actual_approver_id | action    | note                        | responded_at
---+-------------+------------+----------------------+--------------------+-----------+-----------------------------+-------------------
1  | 1           | 1          | 5                    | 5                  | APPROVED  | OK, sesuai rencana tim      | 2025-12-13 14:00:00
2  | 1           | 2          | 8                    | 8                  | APPROVED  | Leave balance OK. No conf.  | 2025-12-13 15:30:00
3  | 1           | 3          | 2                    | 2                  | APPROVED  | Approved. Enjoy your leave. | 2025-12-13 16:45:00
```

**approval_instances - WORKFLOW COMPLETE:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
1  | 1       | 1        | 3             | APPROVED
```

**leave_requests - Status Updated:**

```
id | employee_id | start_date | end_date   | total_days | leave_type    | status
---+-------------+------------+------------+------------+---------------+----------
1  | 1           | 2025-12-20 | 2025-12-27 | 8          | ANNUAL_LEAVE  | APPROVED
```

**Notification to Requester:**

```
From: Approval System
To: budi@company.com
Subject: ✅ Your Leave Request Approved!
Body: Your leave request for 2025-12-20 to 2025-12-27 has been fully approved.
Approvals:
  1. Manager (Roni Wijaya): ✅ APPROVED
  2. HR (Maya Sari): ✅ APPROVED
  3. Director (Siti Wahyuni): ✅ APPROVED
```

---

### 🚫 Alternative Scenario: MANAGER REJECTS

**Timeline:** 2025-12-13 14:30

**Manager Decision:** REJECT

```json
POST /approvals/action
{
  "instanceId": 1,
  "stepOrder": 1,
  "assignedApproverId": 5,
  "actualApproverId": 5,
  "action": "REJECTED",
  "note": "Tidak disetujui. Tim sedang project critical."
}
```

**Database Updates:**

**approval_histories:**

```
id | instance_id | step_order | assigned_approver_id | actual_approver_id | action    | note                                   | responded_at
---+-------------+------------+----------------------+--------------------+-----------+----------------------------------------+-------------------
1  | 1           | 1          | 5                    | 5                  | REJECTED  | Tidak disetujui. Tim sedang critical.   | 2025-12-13 14:30:00
```

**approval_instances - WORKFLOW TERMINATED:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
1  | 1       | 1        | 1             | REJECTED
```

**leave_requests - Status Updated:**

```
id | employee_id | start_date | end_date   | total_days | leave_type    | status
---+-------------+------------+------------+------------+---------------+----------
1  | 1           | 2025-12-20 | 2025-12-27 | 8          | ANNUAL_LEAVE  | REJECTED
```

---

## 👥 SKENARIO 4: DELEGATION

### Situasi

Maya Sari (HR Manager) akan cuti 2025-12-14 hingga 2025-12-20. Dia mendelegasikan tanggung jawab approval ke Eka Putri (Manager HR).

### Step 1: Setup Delegation

**Frontend Form:**

```
Approver: Maya Sari (ID: 8)
Delegate To: Eka Putri (ID: 4)
Start Date: 2025-12-14
End Date: 2025-12-20
Active: Yes
```

**Backend POST:**

```json
POST /approvals/delegates
{
  "approverId": 8,
  "delegateId": 4,
  "startDate": "2025-12-14",
  "endDate": "2025-12-20",
  "isActive": true
}
```

**Database:**

```
id | approver_id | delegate_id | start_date | end_date   | is_active | created_at          | updated_at
---+-------------+-------------+------------+------------+-----------+---------------------+---
1  | 8           | 4           | 2025-12-14 | 2025-12-20 | true      | 2025-12-13 10:00:00 | NULL
```

### Step 2: Approval Request During Delegation Period

**Timeline:** 2025-12-15 (within delegation period)

New leave request submitted:

- Employee: Lisa (ID: 6)
- Start: 2025-12-25
- End: 2025-12-26
- Duration: 2 days

**Approval Instance Created:**

```
id | flow_id | entity_id | current_step | status
---+---------+----------+---------------+----------
2  | 1       | 3        | 1             | IN_PROGRESS
```

Manager approval done, now Step 2 (HR approval needed for Maya Sari - ID: 8)

**System Logic:**

```java
// Check if there's active delegation for this date
Optional<ApprovalDelegate> delegate = delegateRepo.findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
    8,  // Maya Sari
    LocalDate.of(2025, 12, 15),
    LocalDate.of(2025, 12, 15)
);

// delegate.isPresent() = true
// delegateId = 4 (Eka Putri)
// So approval goes to Eka Putri instead of Maya Sari
```

#### HR Review by Eka (Delegated)

**Notification:**

```
From: Approval System
To: eka@company.com
Subject: Leave Request Requires HR Verification (Delegated from Maya Sari)
Body: Lisa Susanti leave request:
  - Period: 2025-12-25 to 2025-12-26
  - Duration: 2 days
  - Manager Approval: ✅ APPROVED
  - Delegated from: Maya Sari (on leave until 2025-12-20)
Action Required: Verify leave balance and approve
```

**Eka APPROVES:**

```json
POST /approvals/action
{
  "instanceId": 2,
  "stepOrder": 2,
  "assignedApproverId": 8,      // Assigned to Maya (original)
  "actualApproverId": 4,         // But Eka (delegate) actually approves
  "action": "APPROVED",
  "note": "Delegated approval by Eka Putri"
}
```

**approval_histories:**

```
id | instance_id | step_order | assigned_approver_id | actual_approver_id | action    | note                          | responded_at
---+-------------+------------+----------------------+--------------------+-----------+-------------------------------+-------------------
5  | 2           | 2          | 8                    | 4                  | APPROVED  | Delegated approval by Eka...  | 2025-12-15 11:00:00
```

**Audit Trail:**

- Assigned to: Maya Sari (ID: 8)
- Actually approved by: Eka Putri (ID: 4) [DELEGATED]
- Period: 2025-12-14 to 2025-12-20

---

## 💾 SQL TEST DATA

### Insert Sample Data Script

```sql
-- ===================================================
-- APPROVAL SYSTEM TEST DATA
-- ===================================================

-- 1. Insert Approval Flow
INSERT INTO approval_flows (flow_name, entity_type, description, created_at)
VALUES (
    'LEAVE_REQUEST_APPROVAL',
    'LEAVE_REQUEST',
    'Approval workflow untuk leave request dengan 3 tahap: Manager → HR → Director',
    CURRENT_TIMESTAMP
);

-- 2. Insert Approval Steps
INSERT INTO approval_steps (flow_id, step_order, role, description, approver_id, created_at)
VALUES 
(1, 1, 'MANAGER', 'Manager langsung mereview dan approve/reject leave request karyawan', 5, CURRENT_TIMESTAMP),
(1, 2, 'HR', 'HR memverifikasi leave balance dan kebijakan cuti', 8, CURRENT_TIMESTAMP),
(1, 3, 'DIRECTOR', 'Director memberikan approval final', 2, CURRENT_TIMESTAMP);

-- 3. Insert Test Leave Requests
INSERT INTO leave_requests (employee_id, start_date, end_date, total_days, leave_type, status, created_at)
VALUES 
(1, '2025-12-20', '2025-12-27', 8, 'ANNUAL_LEAVE', 'IN_PROGRESS', CURRENT_TIMESTAMP),
(6, '2025-12-25', '2025-12-26', 2, 'ANNUAL_LEAVE', 'IN_PROGRESS', CURRENT_TIMESTAMP),
(9, '2025-12-22', '2025-12-24', 3, 'ANNUAL_LEAVE', 'IN_PROGRESS', CURRENT_TIMESTAMP);

-- 4. Insert Approval Instances (auto-created by trigger, but showing manual insert for clarity)
INSERT INTO approval_instances (flow_id, entity_id, current_step, status, created_at)
VALUES 
(1, 1, 1, 'IN_PROGRESS', CURRENT_TIMESTAMP),  -- Budi's leave request at Step 1
(1, 3, 1, 'IN_PROGRESS', CURRENT_TIMESTAMP),  -- Lisa's leave request at Step 1
(1, 5, 1, 'IN_PROGRESS', CURRENT_TIMESTAMP);  -- Bambang's leave request at Step 1

-- 5. Insert Approval Delegates
INSERT INTO approval_delegates (approver_id, delegate_id, start_date, end_date, is_active, created_at)
VALUES 
(8, 4, '2025-12-14', '2025-12-20', true, CURRENT_TIMESTAMP);  -- Maya delegates to Eka for Dec 14-20

-- 6. Insert Sample Approval Histories (after approvals)
INSERT INTO approval_histories (instance_id, step_order, assigned_approver_id, actual_approver_id, action, note, responded_at, created_at)
VALUES 
(1, 1, 5, 5, 'APPROVED', 'OK, sesuai rencana tim.', '2025-12-13 14:00:00', CURRENT_TIMESTAMP),
(1, 2, 8, 8, 'APPROVED', 'Leave balance OK. No conflicts.', '2025-12-13 15:30:00', CURRENT_TIMESTAMP),
(1, 3, 2, 2, 'APPROVED', 'Approved. Enjoy your leave.', '2025-12-13 16:45:00', CURRENT_TIMESTAMP);
```

---

## 💻 JAVA CODE EXAMPLES

### 1. Service Method: Create Leave Request & Trigger Approval

```java
@Service
@Transactional
public class LeaveRequestService {
    
    private final LeaveRequestRepository leaveRepo;
    private final ApprovalInstanceRepository instanceRepo;
    private final ApprovalFlowRepository flowRepo;
    
    public LeaveRequestDto submitLeaveRequest(LeaveFormRequest req) {
        // 1. Create leave request
        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(employeeRepo.getReferenceById(req.employeeId()));
        leave.setStartDate(req.startDate());
        leave.setEndDate(req.endDate());
        long totalDays = ChronoUnit.DAYS.between(req.startDate(), req.endDate()) + 1;
        leave.setTotalDays(totalDays);
        leave.setStatus(ApprovalStatus.IN_PROGRESS);
        
        LeaveRequest saved = leaveRepo.save(leave);
        
        // 2. Auto-create approval instance (or via trigger)
        ApprovalFlow flow = flowRepo.findByFlowName("LEAVE_REQUEST_APPROVAL")
            .orElseThrow(() -> new RuntimeException("Approval flow not found"));
            
        ApprovalInstance instance = new ApprovalInstance();
        instance.setFlow(flow);
        instance.setEntityId(saved.getId());
        instance.setCurrentStep(1);
        instance.setStatus(ApprovalStatus.IN_PROGRESS);
        instanceRepo.save(instance);
        
        return mapToDto(saved);
    }
}
```

### 2. Service Method: Get Next Approver (with Delegation Support)

```java
@Service
public class ApprovalService {
    
    private final ApprovalStepRepository stepRepo;
    private final ApprovalDelegateRepository delegateRepo;
    
    public Employee getNextApprover(ApprovalInstance instance) {
        // Get the next step
        ApprovalStep step = stepRepo.findByFlowIdAndStepOrder(
            instance.getFlow().getId(),
            instance.getCurrentStep()
        ).orElseThrow(() -> new RuntimeException("Step not found"));
        
        Long approverId = step.getApprover().getId();
        LocalDate today = LocalDate.now();
        
        // Check if approver has delegated today
        Optional<ApprovalDelegate> delegate = delegateRepo
            .findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                approverId, today, today
            );
        
        if (delegate.isPresent()) {
            // Return delegate instead of original approver
            return employeeRepo.getReferenceById(delegate.get().getDelegateId());
        }
        
        return step.getApprover();
    }
}
```

### 3. Service Method: Process Approval Action

```java
@Service
@Transactional
public class ApprovalActionService {
    
    private final ApprovalHistoryRepository historyRepo;
    private final ApprovalInstanceRepository instanceRepo;
    private final ApprovalStepRepository stepRepo;
    private final LeaveRequestRepository leaveRepo;
    
    public void processApprovalAction(ApprovalActionRequest req) {
        ApprovalInstance instance = instanceRepo.findById(req.instanceId())
            .orElseThrow(() -> new RuntimeException("Instance not found"));
        
        // 1. Record approval action in history
        ApprovalHistory history = new ApprovalHistory();
        history.setInstance(instance);
        history.setStepOrder(req.stepOrder());
        history.setAssignedApproverId(req.assignedApproverId());
        history.setActualApproverId(req.actualApproverId());
        history.setAction(req.action());  // APPROVED or REJECTED
        history.setNote(req.note());
        history.setRespondedAt(LocalDateTime.now());
        historyRepo.save(history);
        
        // 2. Handle approval decision
        if (req.action() == ApprovalAction.REJECTED) {
            // Workflow ends - reject the request
            instance.setStatus(ApprovalStatus.REJECTED);
            instanceRepo.save(instance);
            
            // Update leave request status
            LeaveRequest leave = leaveRepo.findById(instance.getEntityId())
                .orElseThrow();
            leave.setStatus(ApprovalStatus.REJECTED);
            leaveRepo.save(leave);
            
            // Send rejection notification
            notificationService.sendRejectionNotification(leave, history.getNote());
        } 
        else if (req.action() == ApprovalAction.APPROVED) {
            // Check if this is the final step
            long totalSteps = stepRepo.countByFlowId(instance.getFlow().getId());
            
            if (instance.getCurrentStep() < totalSteps) {
                // Move to next step
                instance.setCurrentStep(instance.getCurrentStep() + 1);
                instanceRepo.save(instance);
                
                // Send notification to next approver
                ApprovalStep nextStep = stepRepo.findByFlowIdAndStepOrder(
                    instance.getFlow().getId(),
                    instance.getCurrentStep()
                ).orElseThrow();
                
                Employee nextApprover = getNextApprover(instance);
                notificationService.sendApprovalNotification(nextApprover, instance);
            } 
            else {
                // All steps approved - final approval
                instance.setStatus(ApprovalStatus.APPROVED);
                instanceRepo.save(instance);
                
                // Update leave request status
                LeaveRequest leave = leaveRepo.findById(instance.getEntityId())
                    .orElseThrow();
                leave.setStatus(ApprovalStatus.APPROVED);
                leaveRepo.save(leave);
                
                // Send approval notification
                notificationService.sendApprovalCompleteNotification(leave);
            }
        }
    }
}
```

### 4. Query: Get Approval History for Audit Trail

```java
@Service
public class ApprovalReportService {
    
    private final ApprovalHistoryRepository historyRepo;
    
    public List<ApprovalHistoryDto> getApprovalTrail(Long instanceId) {
        return historyRepo.findByInstanceIdOrderByStepOrder(instanceId)
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }
    
    private ApprovalHistoryDto mapToDto(ApprovalHistory history) {
        return new ApprovalHistoryDto(
            history.getId(),
            history.getStepOrder(),
            history.getAssignedApproverId(),
            history.getActualApproverId(),
            history.getAction().toString(),
            history.getNote(),
            history.getRespondedAt()
        );
    }
}
```

### 5. Query: Get Pending Approvals for User

```java
@Service
public class ApprovalDashboardService {
    
    private final ApprovalStepRepository stepRepo;
    private final ApprovalInstanceRepository instanceRepo;
    
    public Page<PendingApprovalDto> getPendingApprovalsForUser(Long userId, Pageable page) {
        // Find all active approval steps assigned to this user
        List<ApprovalStep> steps = stepRepo.findByApproverId(userId);
        
        // Get all pending instances at those steps
        List<ApprovalInstance> pendingInstances = instanceRepo.findByStatusAndCurrentStepIn(
            ApprovalStatus.IN_PROGRESS,
            steps.stream().map(ApprovalStep::getStepOrder).collect(Collectors.toList())
        );
        
        return pendingInstances.stream()
            .map(instance -> new PendingApprovalDto(
                instance.getId(),
                instance.getEntityId(),
                instance.getFlow().getFlowName(),
                instance.getCurrentStep(),
                instance.getFlow().getSteps().get(instance.getCurrentStep() - 1).getDescription()
            ))
            .collect(Collectors.toList());
    }
}
```

---

## 🧪 TESTING CHECKLIST

### Manual Testing

- [ ] Setup ApprovalFlow dengan 3 steps
- [ ] Submit LeaveRequest sebagai Budi
- [ ] Verify ApprovalInstance created with currentStep = 1
- [ ] Manager (Roni) approve dari manager dashboard
- [ ] Verify currentStep updated to 2
- [ ] HR (Maya) approve
- [ ] Verify currentStep updated to 3
- [ ] Director (Siti) approve
- [ ] Verify LeaveRequest status = APPROVED
- [ ] Verify complete ApprovalHistory trail

### Delegation Testing

- [ ] Setup delegation: Maya → Eka for 2025-12-14 to 2025-12-20
- [ ] Submit new leave request during delegation period
- [ ] Verify next approver is Eka (delegated) not Maya
- [ ] Eka approve with delegation note
- [ ] Verify ApprovalHistory shows assigned=Maya, actual=Eka

### Rejection Testing

- [ ] Submit leave request
- [ ] Manager reject at step 1
- [ ] Verify ApprovalInstance status = REJECTED
- [ ] Verify LeaveRequest status = REJECTED
- [ ] Verify ApprovalHistory shows REJECTED action

### Query Testing

```java
// Test: Get approval trail
List<ApprovalHistory> trail = historyRepo.findByInstanceId(1L);
Assert.assertEquals(3, trail.size());  // 3 approvals

// Test: Get pending approvals for approver
List<ApprovalInstance> pending = 
    instanceRepo.findByStatusAndFlowIdAndCurrentStep(
        ApprovalStatus.IN_PROGRESS, 1L, 1);
Assert.assertTrue(pending.size() > 0);

// Test: Get delegation for specific date
Optional<ApprovalDelegate> delegate = 
    delegateRepo.findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
        8L, LocalDate.of(2025, 12, 15), LocalDate.of(2025, 12, 15));
Assert.assertTrue(delegate.isPresent());
Assert.assertEquals(4L, delegate.get().getDelegateId());
```

---

## 📊 MONITORING & ANALYTICS

### Query: Approval Statistics

```sql
-- Get average approval time per step
SELECT 
    af.flow_name,
    ah.step_order,
    ROUND(AVG(EXTRACT(EPOCH FROM (ah.responded_at - ah.created_at))::interval)/60, 2) as avg_minutes
FROM approval_histories ah
JOIN approval_instances ai ON ah.instance_id = ai.id
JOIN approval_flows af ON ai.flow_id = af.id
WHERE ah.responded_at IS NOT NULL
GROUP BY af.flow_name, ah.step_order
ORDER BY af.flow_name, ah.step_order;

-- Get rejection rate
SELECT 
    af.flow_name,
    COUNT(CASE WHEN ah.action = 'REJECTED' THEN 1 END) as rejected_count,
    COUNT(*) as total_count,
    ROUND(COUNT(CASE WHEN ah.action = 'REJECTED' THEN 1 END) * 100.0 / COUNT(*), 2) as rejection_rate
FROM approval_histories ah
JOIN approval_instances ai ON ah.instance_id = ai.id
JOIN approval_flows af ON ai.flow_id = af.id
GROUP BY af.flow_name;

-- Get pending approvals by user
SELECT 
    e.full_name,
    e.id as employee_id,
    COUNT(ai.id) as pending_count
FROM approval_instances ai
JOIN approval_steps ast ON ai.current_step = ast.step_order
JOIN employees e ON ast.approver_id = e.id
WHERE ai.status = 'IN_PROGRESS'
GROUP BY e.id, e.full_name
ORDER BY pending_count DESC;
```

---

## 🎯 CONCLUSION

Approval System ini dirancang untuk:

- ✅ Multi-step approval workflows
- ✅ Flexible delegation support
- ✅ Complete audit trail
- ✅ Easy to extend untuk entity types lain
- ✅ Clear separation antara template & execution

**Ready for Production Testing!** 🚀
