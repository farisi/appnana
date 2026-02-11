# 📋 APPROVAL SYSTEM - QUICK REFERENCE GUIDE

**Last Updated:** December 13, 2025  
**Purpose:** Quick lookup untuk testing Approval System

---

## 🎯 QUICK LINKS

1. **[APPROVAL_SYSTEM_TEST_GUIDE.md](APPROVAL_SYSTEM_TEST_GUIDE.md)** - Comprehensive examples dengan data real
2. **[APPROVAL_SYSTEM_API_EXAMPLES.md](APPROVAL_SYSTEM_API_EXAMPLES.md)** - REST API endpoints & cURL examples
3. **[APPROVAL_SYSTEM_TEST_SCENARIOS.md](APPROVAL_SYSTEM_TEST_SCENARIOS.md)** - Test scenarios & assertions
4. **[src/main/resources/db/migration/V20__approval_system_test_data.sql](src/main/resources/db/migration/V20__approval_system_test_data.sql)** - Test data SQL

---

## 🏃 QUICK START (5 MINUTES)

### 1. Load Test Data

```bash
# In database
psql -U postgres -d appnana_db -f V20__approval_system_test_data.sql
```

### 2. Verify Setup

```sql
-- Check flow exists
SELECT * FROM approval_flows;
-- Result: 1 row - LEAVE_REQUEST_APPROVAL

-- Check steps
SELECT * FROM approval_steps WHERE flow_id = 1;
-- Result: 3 rows - Manager, HR, Director

-- Check test leaves
SELECT * FROM leave_requests;
-- Result: 3 rows - Budi, Lisa, Bambang
```

### 3. Manual Testing

```bash
# Login as Manager (Roni)
curl -X POST http://localhost:8080/auth/login \
  -d "email=roni@company.com&password=password"

# Get pending approvals
curl http://localhost:8080/approvals/pending

# Approve
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -d '{"instanceId":1,"stepOrder":1,"assignedApproverId":5,"actualApproverId":5,"action":"APPROVED","note":"OK"}'
```

---

## 📊 ENTITY RELATIONSHIPS

```
ApprovalFlow (1)
├─ ApprovalStep (N) - ordered by stepOrder
│  └─ Contains: role, approver, description
│
├─ ApprovalInstance (N) - one per entity being approved
│  ├─ currentStep: which step in workflow
│  ├─ status: IN_PROGRESS, APPROVED, REJECTED
│  └─ ApprovalHistory (N) - audit trail for each step
│     └─ Contains: assigned_approver, actual_approver, action, note, timestamp

ApprovalDelegate (1:N)
└─ Active during startDate to endDate
   └─ When approved tries to find delegate, if found → delegate approves
      (assignedApproverId ≠ actualApproverId indicates delegation)
```

---

## 🔄 WORKFLOW PROGRESSION

### Happy Path (All Approvals)

```
Step 1        Step 2        Step 3
[MANAGER]  →  [HR]      →  [DIRECTOR]  →  ✅ APPROVED
  ✓APPROVE     ✓APPROVE      ✓APPROVE
```

### Rejection Path

```
Step 1
[MANAGER]  →  ❌ REJECTED (workflow ends)
  ✗REJECT
```

### Delegation Path

```
Step 1        Step 2 (DELEGATED)
[MANAGER]  →  [HR (delegated to Eka)]  →  ✓APPROVE
  ✓APPROVE     ✓APPROVE (by Eka)
  
Audit shows:
- assigned_approver_id = 8 (Maya)
- actual_approver_id = 4 (Eka)
```

---

## 📍 KEY LOCATIONS

### Models (Entities)

- `model/ApprovalFlow.java` - Flow definition template
- `model/ApprovalStep.java` - Step in flow (Manager, HR, Director)
- `model/ApprovalInstance.java` - Running approval (one per entity)
- `model/ApprovalHistory.java` - Audit trail of each action
- `model/ApprovalDelegate.java` - Temporary delegation setup

### Repositories

- `approval/flow/ApprovalFlowRepository.java`
- `approval/ApprovalStepRepository.java`
- `approval/ApprovalInstanceRepository.java`
- `approval/flow/ApprovalHistoryRepository.java`
- `approval/department/ApprovalDelegateRepository.java`

### Services

- `approval/ApprovalService.java` - Main business logic
- `approval/action/ApprovalActionService.java` - Process approval actions
- `approval/department/ApprovalDelegateService.java` - Delegation logic

### Controllers

- `approval/ApprovalController.java` - UI pages
- `approval/action/ApprovalActionController.java` - API endpoints
- `leaves/request/LeaveRequestController.java` - Submit leave requests

### Templates

- `templates/approvals/` - Approval UI pages
- `templates/leaves/requests/` - Leave request forms

### Database

- `db/migration/V12__init_approval_flow_tables.sql` - Schema
- `db/migration/V20__approval_system_test_data.sql` - Test data

---

## 🧪 COMMON TEST SCENARIOS

### Scenario 1: Full Approval

**Test File:** APPROVAL_SYSTEM_TEST_SCENARIOS.md → Scenario 1

1. Budi submits leave request
2. Roni (Manager) approves
3. Maya (HR) approves
4. Siti (Director) approves
5. LeaveRequest status = APPROVED

**Assertions:**

```sql
-- Should have 3 approval_histories (one per step)
SELECT COUNT(*) FROM approval_histories WHERE instance_id = 1;
-- Expected: 3

-- All should be APPROVED
SELECT action FROM approval_histories WHERE instance_id = 1;
-- Expected: APPROVED, APPROVED, APPROVED

-- Instance should be APPROVED
SELECT status FROM approval_instances WHERE id = 1;
-- Expected: APPROVED

-- Leave should be APPROVED
SELECT status FROM leave_requests WHERE id = 1;
-- Expected: APPROVED
```

### Scenario 2: Rejection at Step 1

**Test File:** APPROVAL_SYSTEM_TEST_SCENARIOS.md → Scenario 2

1. Manager rejects at Step 1
2. No further approvals
3. LeaveRequest status = REJECTED

**Assertions:**

```sql
-- Only 1 history (rejection)
SELECT COUNT(*) FROM approval_histories WHERE instance_id = 2;
-- Expected: 1

-- Action is REJECTED
SELECT action FROM approval_histories WHERE instance_id = 2;
-- Expected: REJECTED

-- Instance REJECTED
SELECT status FROM approval_instances WHERE id = 2;
-- Expected: REJECTED

-- No step 2 or 3 approvals
SELECT * FROM approval_histories 
WHERE instance_id = 2 AND step_order > 1;
-- Expected: 0 rows
```

### Scenario 3: Delegation

**Test File:** APPROVAL_SYSTEM_TEST_SCENARIOS.md → Scenario 3

1. Maya delegates to Eka (Dec 14-20)
2. Request submitted on Dec 15
3. Eka approves for Maya
4. History shows: assigned=8, actual=4

**Assertions:**

```sql
-- Delegation exists
SELECT * FROM approval_delegates 
WHERE approver_id = 8 AND delegate_id = 4;
-- Expected: 1 row, is_active=true

-- Approval history shows delegation
SELECT assigned_approver_id, actual_approver_id 
FROM approval_histories 
WHERE instance_id = 3 AND step_order = 2;
-- Expected: assigned=8, actual=4

-- Different IDs = delegation occurred
-- Same IDs = no delegation
```

---

## 🚀 API ENDPOINTS

### Setup (Admin)

```
POST   /api/approval-flows             - Create flow
GET    /api/approval-flows/{id}        - Get flow details
POST   /api/approval-flows/{id}/steps  - Create step
```

### Submit Request (Employee)

```
GET    /leaves/request                 - List my requests
GET    /leaves/request/create          - Form
POST   /leaves/request                 - Submit
```

### Approval (Manager/HR/Director)

```
GET    /approvals/pending              - My pending approvals
POST   /approvals/action               - Approve/Reject
GET    /approvals/history/instance/{id} - Approval trail
```

### Delegation (Admin)

```
POST   /approvals/delegates            - Create delegation
GET    /approvals/delegates            - List delegations
PUT    /approvals/delegates/{id}       - Update delegation
```

---

## ⚙️ CONFIGURATION

### application.properties

```properties
# Approval system uses default Spring config
# No special settings needed (uses PostgreSQL, JPA, transactions)
```

### Database Connection

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/appnana_db
spring.datasource.username=postgres
spring.datasource.password=password
```

---

## 📝 TESTING TIPS

### Running Unit Tests

```bash
# Single test
mvn test -Dtest=ApprovalServiceTest

# All approval tests
mvn test -Dtest=*Approval*

# With coverage
mvn test jacoco:report
```

### Debugging Approvals

```sql
-- Check approval flow status
SELECT 
    ai.id, ai.current_step, ai.status,
    af.flow_name,
    e.full_name as employee,
    ah.action
FROM approval_instances ai
JOIN approval_flows af ON ai.flow_id = af.id
JOIN leave_requests lr ON ai.entity_id = lr.id
JOIN employees e ON lr.employee_id = e.id
LEFT JOIN approval_histories ah ON ai.id = ah.instance_id
ORDER BY ai.id, ah.step_order;
```

### Check Delegation Active

```sql
-- What delegations are active today?
SELECT approver_id, delegate_id, start_date, end_date
FROM approval_delegates
WHERE is_active = true
  AND start_date <= CURRENT_DATE
  AND end_date >= CURRENT_DATE;
```

### Get Pending for Approver

```sql
-- What's pending for Roni (ID=5)?
SELECT 
    ai.id as instance_id,
    e.full_name as employee,
    lr.start_date, lr.end_date, lr.total_days,
    ast.role, ast.description
FROM approval_instances ai
JOIN approval_flows af ON ai.flow_id = af.id
JOIN approval_steps ast ON af.id = ast.flow_id 
    AND ai.current_step = ast.step_order
JOIN leave_requests lr ON ai.entity_id = lr.id
JOIN employees e ON lr.employee_id = e.id
WHERE ast.approver_id = 5
  AND ai.status = 'IN_PROGRESS'
ORDER BY ai.created_at DESC;
```

---

## 🐛 TROUBLESHOOTING

### Problem: Instance not moving to next step

**Check:**

- Is there a step_order = current_step + 1?
- Is it assigned to someone?
- Any transaction issues?

```sql
-- Verify step exists
SELECT * FROM approval_steps 
WHERE flow_id = 1 AND step_order = 2;
```

### Problem: Delegation not working

**Check:**

- Is delegation active? (`is_active = true`)
- Is date range correct? (`start_date <= today <= end_date`)
- Did you pass both approver_id and delegate_id correctly?

```sql
-- Check delegation query
SELECT * FROM approval_delegates
WHERE approver_id = 8
  AND is_active = true
  AND start_date <= '2025-12-15'::DATE
  AND end_date >= '2025-12-15'::DATE;
```

### Problem: Wrong person approving

**Check:**

- `assigned_approver_id` - who should approve
- `actual_approver_id` - who actually approved
- If different → delegation occurred

```sql
SELECT assigned_approver_id, actual_approver_id, action
FROM approval_histories
WHERE instance_id = 1;
```

---

## 📚 DOCUMENT STRUCTURE

```
APPROVAL_SYSTEM_TEST_GUIDE.md
├── Skenario 1-4 dengan timeline
├── Data setup details
├── Skenario 2-4 dengan variations
└── Monitoring queries

APPROVAL_SYSTEM_API_EXAMPLES.md
├── Setup endpoints
├── Submit request
├── Approval actions
├── Delegation management
├── Query endpoints
└── Postman collection

APPROVAL_SYSTEM_TEST_SCENARIOS.md
├── Test setup & prerequisites
├── Scenario 1: Happy path (4 test cases)
├── Scenario 2: Rejection
├── Scenario 3: Delegation
├── Scenario 4: Invalid flows
├── Data validation tests
├── Integration tests
└── Performance tests

APPROVAL_SYSTEM_QUICK_REFERENCE.md (THIS FILE)
├── Quick links
├── 5-minute quick start
├── Entity relationships
├── Workflow diagrams
└── Common test scenarios
```

---

## ✅ CHECKLIST FOR TESTING

- [ ] Load test data SQL
- [ ] Verify approval flow in database
- [ ] Login as different roles
- [ ] Submit leave request
- [ ] Check pending approvals appear
- [ ] Manager approves
- [ ] Check instance moved to step 2
- [ ] HR approves
- [ ] Check instance moved to step 3
- [ ] Director approves
- [ ] Check leave request APPROVED
- [ ] Check approval history has 3 records
- [ ] Test rejection scenario
- [ ] Test delegation scenario
- [ ] Verify email notifications
- [ ] Check audit trail complete

---

**Questions? Check the main test guide documents!** 📖
