# 📋 APPROVAL SYSTEM - TESTING DOCUMENTATION INDEX

**Created:** December 13, 2025  
**Purpose:** Complete testing guide untuk Approval System dengan contoh data dan skenario

---

## 📑 DOKUMENTASI YANG DISEDIAKAN

### 1. 🎯 **APPROVAL_SYSTEM_QUICK_REFERENCE.md**

**Tujuan:** Quick lookup reference untuk testing  
**Konten:**

- Quick start dalam 5 menit
- Entity relationships diagram
- Workflow progression paths
- Common test scenarios
- API endpoints summary
- Troubleshooting guide
- Testing checklist

**Best for:** Ketika Anda butuh jawaban cepat atau lookup reference

---

### 2. 📋 **APPROVAL_SYSTEM_TEST_GUIDE.md**

**Tujuan:** Panduan komprehensif dengan contoh data real  
**Konten:**

- Skenario 1: Setup Approval Flow (3 steps)
- Skenario 2: User submit leave request
- Skenario 3: Complete workflow execution
  - Step 1: Manager review
  - Step 2: HR review
  - Step 3: Director approval
- Skenario 4: Delegation setup & execution
- Alternative scenario: Manager rejection
- Employee data reference
- SQL test data examples
- Java code examples
- Testing checklist
- Monitoring & analytics queries

**Best for:** Memahami workflow lengkap dengan data real yang bisa digunakan

---

### 3. 📡 **APPROVAL_SYSTEM_API_EXAMPLES.md**

**Tujuan:** REST API documentation dengan cURL & Postman examples  
**Konten:**

- Base configuration
- Setup Approval Flow API
- Create Approval Steps API
- Submit Leave Request API
- Approval Actions API
  - Manager Approves
  - HR Approves
  - Director Final Approval
  - Manager Rejects
- Delegation Management API
  - Create delegation
  - List delegations
  - Update delegation
  - Deactivate delegation
- Query & Reporting API
- Postman Collection JSON
- JavaScript Fetch examples
- Quick start guide

**Best for:** Testing dengan API directly atau import ke Postman

---

### 4. 🧪 **APPROVAL_SYSTEM_TEST_SCENARIOS.md**

**Tujuan:** Detailed test scenarios dengan expected results & assertions  
**Konten:**

- Test setup & prerequisites
- Scenario 1: Happy Path (Full Approval)
  - Test Case 001: Submit leave request
  - Test Case 002: Manager approval
  - Test Case 003: HR approval
  - Test Case 004: Director final approval
  - Java unit test code untuk setiap step
  - SQL verification queries
  - Detailed assertions
- Scenario 2: Manager Rejection
  - Workflow terminates at step 1
  - Expected outcomes & assertions
- Scenario 3: Approval with Delegation
  - Setup delegation
  - Delegated approval
  - Audit trail verification
- Scenario 4: Invalid Flows
  - Invalid step order
  - Unauthorized approver
  - Completed workflow
- Data Validation Tests
- Integration Tests
- Performance Tests
- Java test code examples
- SQL verification queries
- Manual testing checklist

**Best for:** Comprehensive testing dengan unit tests & assertions

---

### 5. 💾 **V20__approval_system_test_data.sql**

**Location:** `src/main/resources/db/migration/V20__approval_system_test_data.sql`  
**Tujuan:** Flyway migration dengan test data  
**Konten:**

- Setup approval flow (LEAVE_REQUEST_APPROVAL)
- Create 3 approval steps (Manager → HR → Director)
- Create 3 test leave requests (Budi, Lisa, Bambang)
- Create 3 approval instances
- Setup delegation (Maya → Eka)
- Approval history untuk 3 skenario:
  - Scenario 1: Full approval (3 steps APPROVED)
  - Scenario 2: Delegation (Eka approves for Maya)
  - Scenario 3: Rejection (Manager rejects at step 1)
- Verification queries (SQL SELECT)
- Data summary comments

**Best for:** Load test data dengan satu command

---

## 🚀 QUICK START (PILIH SALAH SATU)

### Option A: Quick Test dalam 5 Menit

1. Baca: **APPROVAL_SYSTEM_QUICK_REFERENCE.md**
2. Load SQL: `V20__approval_system_test_data.sql`
3. Buka Postman atau cURL
4. Eksekusi API calls dari quick reference

### Option B: Comprehensive Testing

1. Baca: **APPROVAL_SYSTEM_TEST_GUIDE.md** (understand workflow)
2. Baca: **APPROVAL_SYSTEM_TEST_SCENARIOS.md** (setup test cases)
3. Load: **V20__approval_system_test_data.sql**
4. Jalankan: Manual testing checklist

### Option C: API Testing dengan Postman

1. Baca: **APPROVAL_SYSTEM_API_EXAMPLES.md**
2. Import Postman Collection JSON
3. Setup environment variables
4. Jalankan requests satu per satu

### Option D: Unit Testing

1. Baca: **APPROVAL_SYSTEM_TEST_SCENARIOS.md**
2. Copy Java test code
3. Modify untuk test environment
4. Jalankan `mvn test`

---

## 📊 WORKFLOW OVERVIEW

```
┌─────────────────────────────────────────────────┐
│         APPROVAL SYSTEM WORKFLOW                │
└─────────────────────────────────────────────────┘

1. SETUP (One-time)
   └─ Create ApprovalFlow "LEAVE_REQUEST_APPROVAL"
      └─ Create 3 Steps: Manager → HR → Director

2. EMPLOYEE SUBMITS
   └─ Submit LeaveRequest
      └─ ApprovalInstance created (currentStep = 1)
         └─ Manager notified

3. STEP 1: MANAGER REVIEW
   └─ Manager approves/rejects
      └─ If APPROVED: Move to Step 2, HR notified
      └─ If REJECTED: Workflow ends, Employee notified

4. STEP 2: HR REVIEW
   └─ HR approves/rejects
      └─ If APPROVED: Move to Step 3, Director notified
      └─ If REJECTED: Workflow ends, Employee notified
      └─ Note: If delegation active, Delegate approves instead

5. STEP 3: DIRECTOR APPROVAL
   └─ Director approves/rejects
      └─ If APPROVED: Workflow complete ✅
         ├─ LeaveRequest status = APPROVED
         ├─ Leave balance updated
         └─ Employee notified
      └─ If REJECTED: Workflow ends, Employee notified

6. DELEGATION (Optional)
   └─ Setup: Approver delegates to Delegate (date range)
      └─ During delegation period:
         ├─ System finds active delegation
         ├─ Notifies Delegate instead of Approver
         ├─ Delegate approves (actualApproverId = Delegate)
         └─ Audit shows: assigned ≠ actual (delegation)
```

---

## 🎯 TEST DATA PROVIDED

### Employees (untuk reference)

```
ID | Name            | Role          | Email
---+-----------------+---------------+------------------
1  | Budi Santoso    | IT Staff      | budi@company.com
2  | Siti Wahyuni    | Director      | siti@company.com
4  | Eka Putri       | HR Manager    | eka@company.com
5  | Roni Wijaya     | IT Manager    | roni@company.com
6  | Lisa Susanti    | IT Staff      | lisa@company.com
8  | Maya Sari       | HR Manager    | maya@company.com
9  | Bambang Irawan  | IT Staff      | bambang@company.com
```

### Approval Flow

```
Flow: LEAVE_REQUEST_APPROVAL
├─ Step 1: MANAGER (Roni Wijaya - ID: 5)
├─ Step 2: HR (Maya Sari - ID: 8)
└─ Step 3: DIRECTOR (Siti Wahyuni - ID: 2)
```

### Test Scenarios

```
Scenario 1: Budi requests leave
├─ Status: All 3 steps APPROVED → Result: APPROVED ✅

Scenario 2: Lisa requests leave + Delegation
├─ Delegation: Maya (8) → Eka (4) during Dec 14-20
├─ Status: Step 2 approved by Eka (delegated)
└─ Audit: assigned=8, actual=4

Scenario 3: Bambang requests leave
├─ Status: Rejected at Step 1
└─ Result: REJECTED ❌
```

---

## 📚 HOW TO USE EACH DOCUMENT

### APPROVAL_SYSTEM_QUICK_REFERENCE.md

```
Use when:
✓ You need quick answers
✓ Looking for API endpoint URL
✓ Checking SQL queries
✓ Debugging issues
✓ Need a checklist

Sections:
- Quick start
- Entity relationships
- Workflow diagrams
- Common scenarios
- API endpoints
- Configuration
- Troubleshooting
```

### APPROVAL_SYSTEM_TEST_GUIDE.md

```
Use when:
✓ Want to understand complete flow
✓ Need real-world examples
✓ Setup test environment
✓ Manual testing

Sections:
- Setup approval flow
- Employee submits request
- Complete workflow (3 steps)
- Alternative scenarios
- SQL test data
- Java code examples
- Verification queries
```

### APPROVAL_SYSTEM_API_EXAMPLES.md

```
Use when:
✓ Testing via REST API
✓ Want cURL examples
✓ Using Postman
✓ Integration testing

Sections:
- Base configuration
- Setup endpoints
- Submit endpoints
- Approval endpoints
- Delegation endpoints
- Query endpoints
- Postman collection
```

### APPROVAL_SYSTEM_TEST_SCENARIOS.md

```
Use when:
✓ Writing unit tests
✓ Need test assertions
✓ Detailed scenario execution
✓ Performance testing

Sections:
- Setup & prerequisites
- Happy path (4 test cases)
- Rejection scenario
- Delegation scenario
- Data validation
- Integration tests
- Java test code
- SQL assertions
```

### V20__approval_system_test_data.sql

```
Use when:
✓ Loading test data to database
✓ Setting up test environment

Commands:
- psql -U postgres -d appnana_db -f V20__approval_system_test_data.sql
```

---

## ✅ COMPLETE TESTING CHECKLIST

### Preparation

- [ ] Database initialized
- [ ] Migrations applied (V1-V19)
- [ ] Load test data (V20)
- [ ] Java 21 & Spring Boot running
- [ ] Postman installed (optional)

### Setup Phase

- [ ] Create ApprovalFlow via API
- [ ] Create 3 ApprovalSteps
- [ ] Verify in database
- [ ] Check employees exist

### Submit Phase (Employee)

- [ ] Login as Budi
- [ ] Submit leave request
- [ ] Verify LeaveRequest created
- [ ] Verify ApprovalInstance created
- [ ] Check Step 1 (Manager)

### Approval Phase 1 (Manager)

- [ ] Login as Roni (Manager)
- [ ] View pending approvals
- [ ] Approve leave request
- [ ] Verify Step 2 (HR)
- [ ] Check notification sent

### Approval Phase 2 (HR)

- [ ] Login as Maya (HR)
- [ ] View pending approval
- [ ] Review leave balance
- [ ] Approve
- [ ] Verify Step 3 (Director)

### Approval Phase 3 (Director)

- [ ] Login as Siti (Director)
- [ ] Final approval
- [ ] Verify LeaveRequest APPROVED
- [ ] Check leave balance updated

### Delegation Testing

- [ ] Setup delegation
- [ ] Submit during delegation period
- [ ] Verify delegate receives notification
- [ ] Delegate approves
- [ ] Check audit trail shows delegation

### Rejection Testing

- [ ] Manager rejects at Step 1
- [ ] Verify workflow ends
- [ ] Check employee notification
- [ ] Confirm no Step 2/3 approvals

### Verification

- [ ] Check complete audit trail
- [ ] Verify all timestamps
- [ ] Confirm comments preserved
- [ ] Review database consistency

---

## 🎓 LEARNING PATH

**For Beginners:**

1. Read APPROVAL_SYSTEM_QUICK_REFERENCE.md (overview)
2. Read APPROVAL_SYSTEM_TEST_GUIDE.md (Scenario 1 only)
3. Load test data
4. Manual test happy path
5. Check SQL verification queries

**For Developers:**

1. Read APPROVAL_SYSTEM_TEST_GUIDE.md (complete)
2. Read APPROVAL_SYSTEM_TEST_SCENARIOS.md
3. Load test data
4. Copy Java test code
5. Modify & run tests
6. Check assertions

**For QA/Testers:**

1. Read APPROVAL_SYSTEM_QUICK_REFERENCE.md
2. Read APPROVAL_SYSTEM_API_EXAMPLES.md
3. Load test data
4. Use Postman to execute flows
5. Manual testing checklist

**For Architects/DevOps:**

1. Read APPROVAL_SYSTEM_QUICK_REFERENCE.md (overview)
2. Review database schema (V12, V15, V20)
3. Check API endpoints
4. Review performance tests
5. Plan monitoring

---

## 📝 FILE LOCATIONS

```
Project Root (d:\development\java\appnana\)
├── APPROVAL_SYSTEM_QUICK_REFERENCE.md ← START HERE
├── APPROVAL_SYSTEM_TEST_GUIDE.md
├── APPROVAL_SYSTEM_API_EXAMPLES.md
├── APPROVAL_SYSTEM_TEST_SCENARIOS.md
└── src/main/resources/db/migration/
    └── V20__approval_system_test_data.sql
```

---

## 🔗 CROSS-REFERENCES

When reading:

- **APPROVAL_SYSTEM_QUICK_REFERENCE.md** → Refer to test guide for details
- **APPROVAL_SYSTEM_TEST_GUIDE.md** → See API examples for endpoint URLs
- **APPROVAL_SYSTEM_API_EXAMPLES.md** → Check test scenarios for assertions
- **APPROVAL_SYSTEM_TEST_SCENARIOS.md** → Load V20 test data for execution
- **V20__approval_system_test_data.sql** → Used by all other documents

---

## 🚀 READY TO START?

### Step 1: Choose Your Path

- [ ] Quick testing (5 minutes) → Use Quick Reference
- [ ] Comprehensive guide → Use Test Guide
- [ ] API testing → Use API Examples
- [ ] Unit testing → Use Test Scenarios

### Step 2: Load Data

```bash
psql -U postgres -d appnana_db -f src/main/resources/db/migration/V20__approval_system_test_data.sql
```

### Step 3: Test

Choose one:

- [ ] Manual testing via UI
- [ ] cURL commands
- [ ] Postman collection
- [ ] Unit tests

### Step 4: Verify

Run SQL queries to verify results

---

## 📞 TROUBLESHOOTING

**Q: Database error when loading V20?**
A: Check prerequisites in APPROVAL_SYSTEM_TEST_SCENARIOS.md

**Q: API returns 403 Forbidden?**
A: Check you're logged in with correct role - see employee list

**Q: Approval history empty?**
A: Make sure ApprovalInstance exists before trying to approve

**Q: Delegation not working?**
A: Verify date range includes today - see Quick Reference troubleshooting

---

## ✨ SUMMARY

You now have **complete test documentation** with:

- ✅ 4 comprehensive markdown documents
- ✅ 1 SQL migration file with test data
- ✅ Workflow diagrams & entity relationships
- ✅ Real-world scenarios (Happy path, Rejection, Delegation)
- ✅ REST API examples (cURL, JavaScript, Postman)
- ✅ Unit test code & SQL assertions
- ✅ Performance & validation tests
- ✅ Quick reference & troubleshooting guide

**Everything you need to test the Approval System!** 🎉

---

**Start with:** APPROVAL_SYSTEM_QUICK_REFERENCE.md  
**Then move to:** The document matching your testing needs
