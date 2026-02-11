# 🧪 APPROVAL SYSTEM - TEST SCENARIOS & EXPECTED RESULTS

**Document Version:** 1.0  
**Date:** December 13, 2025  
**Purpose:** Comprehensive test scenarios dengan expected results dan assertions

---

## 📋 TABLE OF CONTENTS

1. [Test Setup](#test-setup)
2. [Scenario 1: Happy Path - Full Approval](#scenario-1-happy-path---full-approval)
3. [Scenario 2: Manager Rejection](#scenario-2-manager-rejection)
4. [Scenario 3: Approval with Delegation](#scenario-3-approval-with-delegation)
5. [Scenario 4: Skip Step (if applicable)](#scenario-4-invalid-flows)
6. [Data Validation Tests](#data-validation-tests)
7. [Integration Tests](#integration-tests)
8. [Performance Tests](#performance-tests)

---

## 🔧 TEST SETUP

### Prerequisites

```
✓ Database: PostgreSQL initialized
✓ Flyway migrations: Applied (V1-V19)
✓ Sample data: Loaded (employees, departments, positions)
✓ Approval flow: Created (LEAVE_REQUEST_APPROVAL with 3 steps)
✓ Test users: Login as different roles ready
```

### Test Data Import

```bash
# Run test data script
psql -U postgres -d appnana_db -f approval_test_data.sql
```

### Test Environment

```
Base URL: http://localhost:8080
Database: PostgreSQL (appnana_db)
Java Version: 21 LTS
Spring Boot: 3.5.5
```

---

## ✅ SCENARIO 1: HAPPY PATH - FULL APPROVAL

### Overview

Budi (IT Staff) submits leave request → Manager approves → HR approves → Director approves → Final status: APPROVED

### Timeline

- **T+0**: Employee submits leave request
- **T+2h**: Manager approves
- **T+4h**: HR approves  
- **T+6h**: Director approves (COMPLETE)

### STEP 1: Submit Leave Request

**Test Case ID:** `APPROVAL-S1-001`  
**Actor:** Budi Santoso (Employee, ID: 1)  
**Action:** Submit leave request

**Input Data:**

```json
{
  "employeeId": 1,
  "startDate": "2025-12-20",
  "endDate": "2025-12-27",
  "leaveType": "ANNUAL_LEAVE"
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 303 (Redirect) | `response.status == 303` |
| Redirect URL | `/leaves/request` | Contains `leaves/request` |
| LeaveRequest Created | Record in DB | `leaveRepo.count() == 1` |
| LeaveRequest Status | `IN_PROGRESS` | `leave.status == ApprovalStatus.IN_PROGRESS` |
| LeaveRequest Total Days | `8` | `leave.totalDays == 8` |
| ApprovalInstance Created | Record in DB | `instanceRepo.count() == 1` |
| Instance Status | `IN_PROGRESS` | `instance.status == ApprovalStatus.IN_PROGRESS` |
| Instance Current Step | `1` | `instance.currentStep == 1` |
| Notification Sent | Manager notified | Email queue contains notification |

**SQL Verification:**

```sql
-- Verify LeaveRequest
SELECT * FROM leave_requests WHERE employee_id = 1;
-- Expected: 1 row with status = 'IN_PROGRESS', total_days = 8

-- Verify ApprovalInstance
SELECT * FROM approval_instances WHERE entity_id = 1;
-- Expected: 1 row with current_step = 1, status = 'IN_PROGRESS'

-- Verify no approval history yet
SELECT * FROM approval_histories WHERE instance_id = 1;
-- Expected: 0 rows (no approvals yet)
```

**Java Test Code:**

```java
@Test
public void testSubmitLeaveRequest() {
    // Arrange
    LeaveFormRequest request = new LeaveFormRequest(
        null,
        1L,  // Budi
        LocalDate.of(2025, 12, 20),
        LocalDate.of(2025, 12, 27),
        AttendanceStatus.ANNUAL_LEAVE,
        null,
        null
    );
    
    // Act
    leaveRequestService.store(request);
    
    // Assert - LeaveRequest
    List<LeaveRequest> leaves = leaveRepo.findAll();
    assertEquals(1, leaves.size());
    LeaveRequest leave = leaves.get(0);
    assertEquals(1L, leave.getEmployee().getId());
    assertEquals(ApprovalStatus.IN_PROGRESS, leave.getStatus());
    assertEquals(8L, leave.getTotalDays());
    
    // Assert - ApprovalInstance (auto-created)
    List<ApprovalInstance> instances = instanceRepo.findAll();
    assertEquals(1, instances.size());
    ApprovalInstance instance = instances.get(0);
    assertEquals(leave.getId(), instance.getEntityId());
    assertEquals(1, instance.getCurrentStep());
    assertEquals(ApprovalStatus.IN_PROGRESS, instance.getStatus());
}
```

---

### STEP 2: Manager Approves (Step 1)

**Test Case ID:** `APPROVAL-S1-002`  
**Actor:** Roni Wijaya (Manager, ID: 5)  
**Action:** Approve leave request at step 1

**Input Data:**

```json
{
  "instanceId": 1,
  "stepOrder": 1,
  "assignedApproverId": 5,
  "actualApproverId": 5,
  "action": "APPROVED",
  "note": "OK, sesuai dengan rencana tim."
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 200 (OK) | `response.status == 200` |
| Response Success | `true` | `response.success == true` |
| Next Step | `2` | `response.nextStep == 2` |
| ApprovalHistory Created | Record in DB | `historyRepo.count() == 1` |
| History Action | `APPROVED` | `history.action == ApprovalAction.APPROVED` |
| History Approver IDs | 5, 5 | `history.assigned == 5 && history.actual == 5` |
| Instance Current Step | `2` | `instance.currentStep == 2` |
| Instance Status | `IN_PROGRESS` | Still processing |
| Next Approver | Maya Sari (ID: 8) | HR manager |

**SQL Verification:**

```sql
-- Verify ApprovalHistory
SELECT * FROM approval_histories WHERE instance_id = 1;
-- Expected: 1 row with step_order = 1, action = 'APPROVED', assigned_approver_id = 5

-- Verify Instance updated
SELECT current_step, status FROM approval_instances WHERE id = 1;
-- Expected: current_step = 2, status = 'IN_PROGRESS'

-- Verify LeaveRequest unchanged
SELECT status FROM leave_requests WHERE id = 1;
-- Expected: status = 'IN_PROGRESS' (still in approval)
```

**Java Test Code:**

```java
@Test
public void testManagerApproval() {
    // Setup: Create instance
    createLeaveRequestAndInstance(1L);
    
    // Arrange
    ApprovalActionRequest request = new ApprovalActionRequest(
        1L,           // instanceId
        1,            // stepOrder
        5L,           // assignedApproverId
        5L,           // actualApproverId
        ApprovalAction.APPROVED,
        "OK, sesuai dengan rencana tim."
    );
    
    // Act
    approvalService.processApprovalAction(request);
    
    // Assert - History
    List<ApprovalHistory> histories = historyRepo.findByInstanceId(1L);
    assertEquals(1, histories.size());
    ApprovalHistory history = histories.get(0);
    assertEquals(1, history.getStepOrder());
    assertEquals(ApprovalAction.APPROVED, history.getAction());
    assertEquals(5L, history.getAssignedApproverId());
    assertEquals(5L, history.getActualApproverId());
    
    // Assert - Instance moved to step 2
    ApprovalInstance instance = instanceRepo.findById(1L).get();
    assertEquals(2, instance.getCurrentStep());
    assertEquals(ApprovalStatus.IN_PROGRESS, instance.getStatus());
    
    // Assert - Leave request still IN_PROGRESS
    LeaveRequest leave = leaveRepo.findById(1L).get();
    assertEquals(ApprovalStatus.IN_PROGRESS, leave.getStatus());
}
```

---

### STEP 3: HR Approves (Step 2)

**Test Case ID:** `APPROVAL-S1-003`  
**Actor:** Maya Sari (HR Manager, ID: 8)  
**Action:** Approve leave request at step 2

**Input Data:**

```json
{
  "instanceId": 1,
  "stepOrder": 2,
  "assignedApproverId": 8,
  "actualApproverId": 8,
  "action": "APPROVED",
  "note": "Leave balance verified. 12 days available, requesting 8 days. OK."
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 200 (OK) | `response.status == 200` |
| ApprovalHistory Created | Record in DB | `historyRepo.count() == 2` |
| History Step Order | `2` | `history.stepOrder == 2` |
| Instance Current Step | `3` | `instance.currentStep == 3` |
| Instance Status | `IN_PROGRESS` | Last step pending |
| Next Approver | Siti Wahyuni (ID: 2) | Director |

**SQL Verification:**

```sql
-- Verify ApprovalHistory
SELECT * FROM approval_histories WHERE instance_id = 1 ORDER BY step_order;
-- Expected: 2 rows
--   Row 1: step_order = 1, action = 'APPROVED', assigned = 5
--   Row 2: step_order = 2, action = 'APPROVED', assigned = 8

-- Verify Instance at Step 3
SELECT current_step, status FROM approval_instances WHERE id = 1;
-- Expected: current_step = 3, status = 'IN_PROGRESS'
```

**Java Test Code:**

```java
@Test
public void testHRApproval() {
    // Setup: Manager already approved
    testManagerApproval();
    
    // Arrange
    ApprovalActionRequest request = new ApprovalActionRequest(
        1L, 2, 8L, 8L, ApprovalAction.APPROVED,
        "Leave balance verified. 12 days available, requesting 8 days."
    );
    
    // Act
    approvalService.processApprovalAction(request);
    
    // Assert - Total 2 histories
    List<ApprovalHistory> histories = historyRepo.findByInstanceId(1L);
    assertEquals(2, histories.size());
    
    ApprovalHistory hr_history = histories.get(1);
    assertEquals(2, hr_history.getStepOrder());
    assertEquals(ApprovalAction.APPROVED, hr_history.getAction());
    assertEquals(8L, hr_history.getAssignedApproverId());
    
    // Assert - Instance moved to Step 3
    ApprovalInstance instance = instanceRepo.findById(1L).get();
    assertEquals(3, instance.getCurrentStep());
    assertEquals(ApprovalStatus.IN_PROGRESS, instance.getStatus());
}
```

---

### STEP 4: Director Final Approval (Step 3)

**Test Case ID:** `APPROVAL-S1-004`  
**Actor:** Siti Wahyuni (Director, ID: 2)  
**Action:** Final approval at step 3

**Input Data:**

```json
{
  "instanceId": 1,
  "stepOrder": 3,
  "assignedApproverId": 2,
  "actualApproverId": 2,
  "action": "APPROVED",
  "note": "Approved. Enjoy your leave break."
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 200 (OK) | Success response |
| ApprovalHistory Created | 3 total | `historyRepo.count() == 3` |
| Instance Status | `APPROVED` | Workflow complete ✅ |
| Instance Current Step | `3` | Still at last step |
| LeaveRequest Status | `APPROVED` | ✅ Final status |
| Leave Balance Updated | -8 days | Remaining = 12 - 8 = 4 |
| Notification Sent | Employee & approvers | Email/SMS notification |

**SQL Verification:**

```sql
-- Verify all 3 approval history records
SELECT * FROM approval_histories WHERE instance_id = 1 ORDER BY step_order;
-- Expected: 3 rows, all with action = 'APPROVED'

-- Verify Instance APPROVED
SELECT current_step, status FROM approval_instances WHERE id = 1;
-- Expected: current_step = 3, status = 'APPROVED'

-- Verify Leave Request APPROVED
SELECT id, status, total_days FROM leave_requests WHERE id = 1;
-- Expected: status = 'APPROVED', total_days = 8

-- Verify Leave Balance updated (if applicable)
SELECT employee_id, used, remaining FROM leave_balances WHERE employee_id = 1;
-- Expected: used += 8, remaining -= 8
```

**Java Test Code:**

```java
@Test
public void testDirectorFinalApproval() {
    // Setup: HR already approved
    testHRApproval();
    
    // Arrange
    ApprovalActionRequest request = new ApprovalActionRequest(
        1L, 3, 2L, 2L, ApprovalAction.APPROVED,
        "Approved. Enjoy your leave break."
    );
    
    // Act
    approvalService.processApprovalAction(request);
    
    // Assert - Total 3 histories
    List<ApprovalHistory> histories = historyRepo.findByInstanceId(1L);
    assertEquals(3, histories.size());
    
    // Assert - Instance APPROVED
    ApprovalInstance instance = instanceRepo.findById(1L).get();
    assertEquals(ApprovalStatus.APPROVED, instance.getStatus());
    assertEquals(3, instance.getCurrentStep());
    
    // Assert - Leave Request APPROVED
    LeaveRequest leave = leaveRepo.findById(1L).get();
    assertEquals(ApprovalStatus.APPROVED, leave.getStatus());
    
    // Assert - Leave balance updated
    LeaveBalance balance = leaveBalanceService.getBalance(1L);
    assertEquals(12, balance.getTotal());
    assertEquals(8, balance.getUsed());
    assertEquals(4, balance.getRemaining());
}
```

---

## ❌ SCENARIO 2: MANAGER REJECTION

### Overview

Manager rejects leave request at Step 1 → Workflow terminates → Status: REJECTED

**Test Case ID:** `APPROVAL-S2-001`  
**Actor:** Roni Wijaya (Manager, ID: 5)  
**Action:** Reject leave request

**Input Data:**

```json
{
  "instanceId": 2,
  "stepOrder": 1,
  "assignedApproverId": 5,
  "actualApproverId": 5,
  "action": "REJECTED",
  "note": "Tidak disetujui. Tim sedang project critical. Reschedule untuk Q1 2026."
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 200 (OK) | Success response |
| ApprovalHistory Created | 1 record | REJECTED action |
| History Action | `REJECTED` | `history.action == ApprovalAction.REJECTED` |
| Instance Status | `REJECTED` | Workflow terminated |
| Instance Current Step | `1` | Stays at step 1 |
| LeaveRequest Status | `REJECTED` | ✅ Final status |
| Further Steps | None | No approval at step 2 or 3 |
| Notification | Employee notified | Rejection email sent |

**SQL Verification:**

```sql
-- Verify rejection history
SELECT * FROM approval_histories WHERE instance_id = 2;
-- Expected: 1 row with action = 'REJECTED', step_order = 1

-- Verify Instance REJECTED
SELECT status, current_step FROM approval_instances WHERE id = 2;
-- Expected: status = 'REJECTED', current_step = 1

-- Verify Leave Request REJECTED
SELECT status FROM leave_requests WHERE id = 2;
-- Expected: status = 'REJECTED'

-- Verify no further approvals attempted
SELECT COUNT(*) FROM approval_histories WHERE instance_id = 2;
-- Expected: 1 (only manager's rejection)
```

**Java Test Code:**

```java
@Test
public void testManagerRejection() {
    // Setup
    createLeaveRequestAndInstance(2L);  // Different employee
    
    // Arrange
    ApprovalActionRequest request = new ApprovalActionRequest(
        2L, 1, 5L, 5L, ApprovalAction.REJECTED,
        "Tidak disetujui. Tim sedang project critical."
    );
    
    // Act
    approvalService.processApprovalAction(request);
    
    // Assert - Instance REJECTED (workflow ends)
    ApprovalInstance instance = instanceRepo.findById(2L).get();
    assertEquals(ApprovalStatus.REJECTED, instance.getStatus());
    assertEquals(1, instance.getCurrentStep());
    
    // Assert - Leave Request REJECTED
    LeaveRequest leave = leaveRepo.findById(2L).get();
    assertEquals(ApprovalStatus.REJECTED, leave.getStatus());
    
    // Assert - Only 1 history (no further approvals)
    List<ApprovalHistory> histories = historyRepo.findByInstanceId(2L);
    assertEquals(1, histories.size());
    assertEquals(ApprovalAction.REJECTED, histories.get(0).getAction());
}
```

---

## 👥 SCENARIO 3: APPROVAL WITH DELEGATION

### Overview

Maya delegates to Eka (Dec 14-20) → Eka approves during delegation period → History shows delegation

**Test Case ID:** `APPROVAL-S3-001`  
**Actor:** Roni (Manager), Eka (Delegated HR), Maya (Original HR)  
**Scenario:** Eka approves instead of Maya because Maya delegated

### STEP 1: Setup Delegation

**Input Data:**

```json
{
  "approverId": 8,        // Maya Sari
  "delegateId": 4,        // Eka Putri
  "startDate": "2025-12-14",
  "endDate": "2025-12-20",
  "isActive": true
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 201 (Created) | Record created |
| Delegation Record | 1 row | `delegateRepo.count() == 1` |
| Active | `true` | `delegate.isActive == true` |
| Date Range | 2025-12-14 to 2025-12-20 | Correct dates |

**Java Test Code:**

```java
@Test
public void testSetupDelegation() {
    // Arrange
    ApprovalDelegate delegate = new ApprovalDelegate();
    delegate.setApproverId(8L);     // Maya
    delegate.setDelegateId(4L);     // Eka
    delegate.setStartDate(LocalDate.of(2025, 12, 14));
    delegate.setEndDate(LocalDate.of(2025, 12, 20));
    delegate.setIsActive(true);
    
    // Act
    delegateRepo.save(delegate);
    
    // Assert
    Optional<ApprovalDelegate> found = delegateRepo
        .findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            8L, LocalDate.of(2025, 12, 15), LocalDate.of(2025, 12, 15)
        );
    assertTrue(found.isPresent());
    assertEquals(4L, found.get().getDelegateId());
}
```

### STEP 2: Manager Approves (Step 1)

**Input:** (Same as normal approval)

**Expected:** Manager approval succeeds normally

### STEP 3: Delegated HR Approves (Step 2)

**Timeline:** 2025-12-15 (within delegation period)

**Input Data:**

```json
{
  "instanceId": 3,
  "stepOrder": 2,
  "assignedApproverId": 8,        // Assigned to Maya
  "actualApproverId": 4,          // But Eka (delegate) actually approves
  "action": "APPROVED",
  "note": "Delegated approval by Eka Putri"
}
```

**Expected Outcomes:**

| Check | Expected | Assertion |
|-------|----------|-----------|
| HTTP Status | 200 (OK) | Success |
| History Assigned | `8` (Maya) | `history.assignedApproverId == 8` |
| History Actual | `4` (Eka) | `history.actualApproverId == 4` |
| Action | `APPROVED` | History shows approval |
| Instance Step | `3` | Moved to next step |
| Audit Trail | Delegation clear | Assigned ≠ Actual shows delegation |

**SQL Verification:**

```sql
-- Check approval history
SELECT assigned_approver_id, actual_approver_id, action 
FROM approval_histories 
WHERE instance_id = 3 AND step_order = 2;
-- Expected: assigned = 8 (Maya), actual = 4 (Eka), action = 'APPROVED'

-- This proves Eka (4) approved for Maya (8)
-- The audit trail clearly shows delegation occurred
```

**Java Test Code:**

```java
@Test
public void testDelegatedApproval() {
    // Setup: Delegation + Manager approved
    testSetupDelegation();
    createLeaveRequestAndInstance(3L);
    approveByManager(3L, 1);  // Manager approves step 1
    
    // Arrange: Eka (delegate) approves for Maya on 2025-12-15
    ApprovalActionRequest request = new ApprovalActionRequest(
        3L, 2,
        8L,  // Assigned to Maya
        4L,  // But actually Eka approves
        ApprovalAction.APPROVED,
        "Delegated approval by Eka"
    );
    
    // Act
    approvalService.processApprovalAction(request);
    
    // Assert - Delegation recorded in history
    ApprovalHistory history = historyRepo.findByInstanceIdAndStepOrder(3L, 2).get();
    assertEquals(8L, history.getAssignedApproverId());  // Assigned to Maya
    assertEquals(4L, history.getActualApproverId());    // But Eka approved
    assertEquals(ApprovalAction.APPROVED, history.getAction());
}
```

---

## 🔴 SCENARIO 4: INVALID FLOWS

### Test Case 4.1: Invalid Step Order

**Input:** Try to approve Step 3 when current step is 1

```json
{
  "instanceId": 1,
  "stepOrder": 3,          // ❌ WRONG - should be 1
  "assignedApproverId": 5,
  "actualApproverId": 5,
  "action": "APPROVED"
}
```

**Expected:** ❌ 400 Bad Request - "Invalid step order"

---

### Test Case 4.2: Approval by Unassigned Approver

**Input:** Siti tries to approve at Step 1 (assigned to Roni)

```json
{
  "instanceId": 1,
  "stepOrder": 1,
  "assignedApproverId": 5,           // Roni
  "actualApproverId": 2,             // But Siti trying to approve
  "action": "APPROVED"
}
```

**Expected:** ❌ 403 Forbidden - "Not authorized for this step"

---

### Test Case 4.3: Approval of Completed Workflow

**Input:** Try to approve already APPROVED workflow

**Expected:** ❌ 409 Conflict - "Workflow already complete"

---

## 📊 DATA VALIDATION TESTS

### Test Case 5.1: Invalid Date Range in Leave Request

**Input:**

```json
{
  "employeeId": 1,
  "startDate": "2025-12-27",
  "endDate": "2025-12-20",    // ❌ End before start
  "leaveType": "ANNUAL_LEAVE"
}
```

**Expected:** ❌ 400 Bad Request - "End date must be after start date"

---

### Test Case 5.2: Total Days Calculation

**Input:**

```
startDate: 2025-12-20 (Saturday)
endDate: 2025-12-27 (Saturday)
```

**Expected:** `totalDays = 8`

```
Dec 20 (1), 21 (2), 22 (3), 23 (4), 24 (5), 25 (6), 26 (7), 27 (8)
```

---

## 🔗 INTEGRATION TESTS

### Test Case 6.1: Complete Workflow with Notifications

```java
@Test
@Transactional
public void testCompleteApprovalWorkflowWithNotifications() {
    // 1. Employee submits
    LeaveRequest leave = submitLeaveRequest(1L);
    assertEquals(ApprovalStatus.IN_PROGRESS, leave.getStatus());
    assertEquals(1, notificationQueue.size());  // Manager notified
    
    // 2. Manager approves
    approvalService.processApprovalAction(createApprovalRequest(
        leave.getId(), 1, 5L, ApprovalAction.APPROVED
    ));
    assertEquals(2, notificationQueue.size());  // HR notified
    
    // 3. HR approves
    approvalService.processApprovalAction(createApprovalRequest(
        leave.getId(), 2, 8L, ApprovalAction.APPROVED
    ));
    assertEquals(3, notificationQueue.size());  // Director notified
    
    // 4. Director approves
    approvalService.processApprovalAction(createApprovalRequest(
        leave.getId(), 3, 2L, ApprovalAction.APPROVED
    ));
    
    // Verify final state
    ApprovalInstance instance = instanceRepo.findById(leave.getId()).get();
    assertEquals(ApprovalStatus.APPROVED, instance.getStatus());
    
    LeaveRequest updated = leaveRepo.findById(leave.getId()).get();
    assertEquals(ApprovalStatus.APPROVED, updated.getStatus());
    
    // Employee notification
    assertEquals(4, notificationQueue.size());
}
```

---

## ⚡ PERFORMANCE TESTS

### Test Case 7.1: Query Approval History (N+1 Prevention)

```java
@Test
public void testApprovalHistoryQuery_NoN_Plus_1() {
    // Setup: 100 approval instances with 3 histories each
    setupLargeDataset(100);
    
    // Measure queries
    QueryCounterInterceptor.start();
    
    List<ApprovalHistory> histories = historyRepo.findByInstanceId(1L);
    
    int queryCount = QueryCounterInterceptor.getCount();
    assertEquals(2, queryCount);  // 1 for histories + 1 for instance (N+1 fixed)
    
    // Should NOT be: 1 + 1 (for each related entity) = N+1
}
```

### Test Case 7.2: Large Dataset Approval Processing

```java
@Test
public void testApprovalProcessing_1000Records() {
    setupLargeDataset(1000);
    
    long startTime = System.currentTimeMillis();
    
    // Process 1000 approvals
    for (int i = 1; i <= 1000; i++) {
        approvalService.processApprovalAction(
            createApprovalRequest(i, 1, 5L, ApprovalAction.APPROVED)
        );
    }
    
    long duration = System.currentTimeMillis() - startTime;
    
    // Should complete in < 10 seconds
    assertTrue(duration < 10000, "Processing took too long: " + duration + "ms");
}
```

---

## ✅ TEST EXECUTION SUMMARY

```
Total Test Cases: 18
├── Scenario Tests: 8
│   ├── Happy Path: 4
│   ├── Rejection: 1
│   ├── Delegation: 2
│   └── Invalid Flows: 1
├── Data Validation: 2
├── Integration Tests: 1
├── Performance Tests: 2
└── Manual Testing: (See checklist below)
```

### Manual Testing Checklist

- [ ] **Setup Phase**
  - [ ] Create ApprovalFlow via API
  - [ ] Create ApprovalSteps via API
  - [ ] Verify flow in database

- [ ] **Submit Phase**
  - [ ] Login as employee (Budi)
  - [ ] Submit leave request form
  - [ ] Verify LeaveRequest created
  - [ ] Verify ApprovalInstance created
  - [ ] Check notification email sent to manager

- [ ] **Approval Phase - Manager**
  - [ ] Login as manager (Roni)
  - [ ] View pending approvals dashboard
  - [ ] Click approve
  - [ ] Add comment
  - [ ] Submit approval
  - [ ] Verify next step notified (HR)

- [ ] **Approval Phase - HR**
  - [ ] Login as HR (Maya)
  - [ ] View pending approvals
  - [ ] Review leave balance
  - [ ] Approve
  - [ ] Verify director notified

- [ ] **Approval Phase - Director**
  - [ ] Login as director (Siti)
  - [ ] Final approval
  - [ ] Verify employee notified
  - [ ] Check leave balance updated

- [ ] **Delegation Scenarios**
  - [ ] Setup delegation (Maya → Eka)
  - [ ] Submit during delegation period
  - [ ] Verify Eka receives notification (not Maya)
  - [ ] Eka approves
  - [ ] Verify audit trail shows delegation

- [ ] **Rejection Scenario**
  - [ ] Manager rejects at step 1
  - [ ] Verify workflow ends
  - [ ] Employee receives rejection email
  - [ ] No approvals at steps 2-3

- [ ] **Audit Trail**
  - [ ] View complete approval history
  - [ ] Verify all steps recorded
  - [ ] Check timestamps correct
  - [ ] Verify comments preserved

---

**All test scenarios documented and ready for execution!** ✅
