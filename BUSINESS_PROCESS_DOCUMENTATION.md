# BUSINESS PROCESS DOCUMENTATION

## AppNana HR Management System

**Version:** 1.0  
**Date:** December 3, 2025  
**Status:** UPDATED ✅

---

## TABLE OF CONTENTS

1. [Process Overview](#process-overview)
2. [Employee Onboarding](#employee-onboarding)
3. [Daily Attendance](#daily-attendance)
4. [Leave Management](#leave-management)
5. [Overtime Management](#overtime-management)
6. [Approval Workflow](#approval-workflow)
7. [Contract Management](#contract-management)
8. [Key Performance Indicators](#key-performance-indicators)

---

## PROCESS OVERVIEW

AppNana supports the following core business processes:

| Process | Frequency | Key Actors | Status |
|---------|-----------|-----------|--------|
| Employee Onboarding | Once per hire | HR, Manager, Employee | Daily |
| Attendance Tracking | Daily | Employee, System | Daily |
| Leave Request | As needed | Employee, Manager, HR | On-demand |
| Overtime Approval | Weekly | Employee, Manager | Weekly |
| Contract Management | As needed | HR, Manager | Ongoing |
| Approver Delegation | Occasionally | Manager, HR | As needed |

---

## EMPLOYEE ONBOARDING PROCESS

### Process Flow

```text
START
  ↓
[STEP 1] HR Creates User Account
├─ Create email-based user identity
├─ Set temporary password
├─ Assign to appropriate group (EMPLOYEE/MANAGER/ADMIN)
└─ Grant necessary permissions
  ↓
[STEP 2] HR Creates Employee Record
├─ Link user account to employee (1:1)
├─ Enter personal information (full name, NIK, gender, DOB, contact details)
├─ Assign to department
├─ Assign position
├─ Set initial status: PROBATION
└─ Generate unique presence number
  ↓
[STEP 3] HR Creates Employment Contract
├─ Select contract type (PERMANENT/CONTRACT/INTERNSHIP/FREELANCE)
├─ Set contract dates
├─ Input salary/compensation
└─ Create audit record
  ↓
[STEP 4] HR Initializes Leave Balance
├─ Set fiscal year
├─ Configure total annual entitlement (e.g., 12 days)
├─ Initialize used_leave = 0
├─ Initialize remain_leave = total_entitlement
└─ Create leave balance record
  ↓
[STEP 5] Manager Reviews Setup
├─ Verify employee details
├─ Confirm department assignment
├─ Approve readiness
└─ Send welcome communication
  ↓
[STEP 6] System Ready for Operations
├─ Employee account activated
├─ Employee can access system
├─ Employee appears in team roster
└─ Attendance tracking begins
  ↓
END - EMPLOYEE ONBOARDED
```

### Success Criteria

- ✅ User account created and functional
- ✅ Employee record complete and linked
- ✅ Contract documented
- ✅ Leave balance initialized
- ✅ Employee can login and access system

---

## DAILY ATTENDANCE PROCESS

### Process Flow

```text
START - WORK DAY BEGINS
  ↓
[STEP 1] Employee Check-In (Morning)
├─ Employee arrives at office/location
├─ System records: check-in time, employee ID, attendance date
├─ Status initially set to: PENDING
└─ Check-in recorded
  ↓
[STEP 2] Employee Works (Throughout Day)
├─ Employee performs job duties
├─ May take breaks (not tracked)
└─ Status remains: PENDING
  ↓
[STEP 3] Employee Check-Out (End of Day)
├─ Employee leaves office/location
├─ System records: check-out time
├─ Both check-in and check-out now captured
└─ Attendance marked ready for review
  ↓
[STEP 4] END-OF-DAY REVIEW (HR/Manager)
├─ HR or manager reviews daily attendance records
├─ System calculates working hours (check-out - check-in)
├─ Decision on final status:
│  ├─ PRESENT: Normal working day completed
│  ├─ ABSENT: No check-in and no check-out
│  ├─ SICK_LEAVE: Employee was sick (with proof)
│  ├─ ANNUAL_LEAVE: Employee used approved annual leave
│  └─ BUSINESS_TRIP: Employee on official company business
└─ Final status selected and saved
  ↓
[STEP 5] ATTENDANCE RECORD FINALIZED
├─ Record locked for changes
├─ Audit trail recorded
├─ Timestamp of review recorded
└─ System ready for next day
  ↓
END - ATTENDANCE COMPLETE
```

### Success Criteria

- ✅ Check-in time recorded accurately
- ✅ Check-out time recorded accurately
- ✅ Attendance status assigned
- ✅ Working hours calculated correctly
- ✅ Audit trail maintained

---

## LEAVE MANAGEMENT PROCESS

### Process Flow

```text
START - EMPLOYEE NEEDS TIME OFF
  ↓
[STEP 1] EMPLOYEE INITIATES LEAVE REQUEST
├─ Employee selects: Leave Request form
├─ Inputs required: leave type, start date, end date, reason (optional)
├─ System auto-calculates: total days, validates dates
├─ System displays: current balance, days requested, days remaining
├─ Employee reviews details
└─ Submits leave request
  ↓
[STEP 2] VALIDATION & BALANCE CHECK
├─ System validates request:
│  ├─ Check dates are valid (start ≤ end)
│  ├─ Check start date ≥ today
│  ├─ Check no duplicate requests exist
│  └─ Check no overlapping requests
├─ System checks leave balance:
│  ├─ IF sufficient balance available: PROCEED to Step 3
│  └─ IF insufficient balance: REJECT REQUEST
└─ Validation passed
  ↓
[STEP 3] CREATE APPROVAL INSTANCE
├─ System creates approval workflow instance
├─ Sets initial status: PENDING
├─ Sets current_step: 1
├─ Associates with leave request ID
├─ Determines approval flow type: LEAVE_APPROVAL
└─ Ready for routing to approver
  ↓
[STEP 4] ROUTE TO APPROVER (Level 1)
├─ System identifies:
│  ├─ Employee's department
│  ├─ Department manager (approver)
│  └─ Check for active delegations
├─ If delegation active: Route to delegate instead
├─ Send notification to approver
└─ Approver receives request
  ↓
[STEP 5] FIRST LEVEL APPROVAL (Manager Review)
├─ Manager receives notification
├─ Reviews leave request details
├─ Manager makes decision:
│  ├─ APPROVE: Request moves to next approval level
│  ├─ REJECT: Request denied, end process
│  └─ RETURN: Send back to employee for modification
└─ Action recorded with timestamp
  ↓
[STEP 6] MULTI-LEVEL APPROVAL (If Required)
├─ If more approval levels configured:
│  ├─ Route to next level approver
│  ├─ Repeat approval decision process
│  └─ Continue until all levels approved
├─ System tracks progression
└─ Each level adds decision to audit
  ↓
[STEP 7] APPROVAL COMPLETED - UPDATE BALANCE
├─ Request status: APPROVED
├─ Update leave balance:
│  ├─ used_leave += total_days
│  ├─ remain_leave = total_entitlement - used_leave
│  └─ Save updated balance
├─ Create attendance records:
│  ├─ For each day in leave period
│  ├─ Set status: ANNUAL_LEAVE
│  └─ Attendance system updated
├─ Generate approval certificate
├─ Send approval notification to employee
└─ System ready for employee's leave period
  ↓
[STEP 8] EMPLOYEE ON LEAVE
├─ Employee takes approved leave
├─ System tracks dates based on attendance records
└─ Leave period tracked for compliance
  ↓
END - LEAVE REQUEST COMPLETED
```

### Success Criteria

- ✅ Leave request submitted with valid dates
- ✅ Leave balance validated
- ✅ Approval workflow executed
- ✅ Leave balance updated upon approval
- ✅ Attendance records created
- ✅ Audit trail maintained

---

## OVERTIME MANAGEMENT PROCESS

### Process Flow

```text
START - EMPLOYEE WORKS BEYOND NORMAL HOURS
  ↓
[STEP 1] EMPLOYEE RECORDS OVERTIME
├─ Employee works extra hours
├─ Employee submits Overtime Record:
│  ├─ Overtime date
│  ├─ Hours worked overtime
│  ├─ Reason/project (optional)
│  └─ Supervisor confirmation (optional)
├─ System calculates:
│  ├─ Converted leave hours (e.g., 8 hours = 4 leave hours with 50% conversion)
│  └─ Approval status: PENDING
├─ Employee submits
└─ System accepts record
  ↓
[STEP 2] ROUTE TO MANAGER FOR APPROVAL
├─ System identifies department manager
├─ Check for active delegations
├─ Send notification to manager:
│  ├─ Employee name
│  ├─ Overtime date
│  ├─ Hours worked
│  ├─ Converted leave hours
│  └─ Reason
├─ Manager receives request
└─ Ready for review
  ↓
[STEP 3] MANAGER REVIEWS OVERTIME
├─ Manager verifies:
│  ├─ Overtime is legitimate
│  ├─ Hours are reasonable
│  ├─ Project/reason is valid
│  └─ Employee authorization check
├─ Manager decides:
│  ├─ APPROVE: Overtime request approved, move to Step 4
│  ├─ REJECT: Overtime request denied, no leave conversion occurs, END
│  └─ QUERY: Ask for more information, return to employee for clarification
└─ Decision recorded
  ↓
[STEP 4] CONVERT OVERTIME TO LEAVE
├─ Calculate leave conversion:
│  ├─ Overtime hours × conversion_rate (50%)
│  ├─ Example: 8 hours × 0.5 = 4 leave hours
│  └─ Update leave balance
├─ Update employee record:
│  ├─ Find current year leave balance
│  ├─ remain_leave += converted_hours
│  └─ Create conversion record
├─ Generate conversion certificate
└─ Notify employee of approval
  ↓
[STEP 5] EMPLOYEE CAN USE CONVERTED LEAVE
├─ Employee now has additional leave balance
├─ Can submit leave request using converted hours
├─ Treated same as regular annual leave
├─ Tracked separately in audit trail
└─ System ready for future leave requests
  ↓
END - OVERTIME PROCESSED & CONVERTED
```

### Success Criteria

- ✅ Overtime hours recorded accurately
- ✅ Manager approval obtained
- ✅ Conversion calculation correct
- ✅ Leave balance updated
- ✅ Employee notified

---

## APPROVAL WORKFLOW SYSTEM

### Workflow Architecture

```text
REQUEST
  ↓
CREATE APPROVAL INSTANCE
  ├─ Instance ID
  ├─ Flow ID (references APPROVAL_FLOWS table)
  ├─ Entity Type (from ApprovalFlow: LEAVE_REQUEST, etc.)
  ├─ Entity ID (specific leave_request_id, overtime_id)
  ├─ Current Step: 1
  └─ Status: PENDING
  ↓
STEP 1-N: SEQUENTIAL APPROVAL
  ├─ Get assigned approver for current step
  ├─ Check for active delegation (in APPROVAL_DELEGATES table)
  ├─ Send notification to approver or delegate
  ├─ Approver reviews request
  ├─ Decision:
  │  ├─ APPROVE: 
  │  │  ├─ If more steps → Move to next step
  │  │  └─ If last step → Status = APPROVED, proceed to completion
  │  ├─ REJECT → Status = REJECTED, END
  │  └─ RETURN → Status = RETURNED, send back to requester
  └─ Record approval action in APPROVAL_HISTORIES table
  ↓
COMPLETION
  ├─ Update request status: APPROVED
  ├─ Execute business logic:
  │  └─ For leave: Update leave balance, create attendance records
  │  └─ For overtime: Convert to leave hours
  ├─ Notify all parties
  ├─ Close approval instance
  └─ Request complete
```

### Delegation Logic

```text
APPROVER NEEDED AT STEP N?
  │
  ├─ Check APPROVAL_DELEGATES table
  ├─ Is delegation active (today between start_date and end_date)?
  │  │
  │  ├─ YES → Route to delegate
  │  │
  │  └─ NO → Route to primary approver
  │
  └─ Record who actually approved (audit trail in APPROVAL_HISTORIES)
```

### Success Criteria

- ✅ Request routed to correct approver
- ✅ Delegation applied if active
- ✅ All steps completed in order
- ✅ Final decision accurate
- ✅ Audit trail complete

---

## CONTRACT MANAGEMENT PROCESS

### Process Flow

```text
START - NEW HIRE OR CONTRACT CHANGE
  ↓
[STEP 1] HR INITIATES CONTRACT
├─ Select employee
├─ Determine contract type:
│  ├─ PERMANENT (indefinite employment)
│  ├─ CONTRACT (fixed term)
│  ├─ INTERNSHIP (training period)
│  └─ FREELANCE (project-based)
├─ Set contract dates:
│  ├─ Start date
│  ├─ End date (optional for permanent)
│  └─ Validate start_date ≤ end_date
├─ Input compensation:
│  ├─ Monthly/annual salary
│  ├─ Benefits information
│  └─ Special terms
└─ Create contract record
  ↓
[STEP 2] APPROVAL PROCESS (Optional)
├─ Route to department manager for review
├─ Manager verifies:
│  ├─ Employee details correct
│  ├─ Compensation appropriate
│  └─ Position matches contract
├─ Manager approves/rejects
└─ If rejected, return to HR for revision
  ↓
[STEP 3] SYSTEM ACTIVATION
├─ Mark contract as ACTIVE
├─ Generate contract document
├─ Send to employee for signing
├─ Archive in system
├─ Update employee record:
│  └─ Link to active contract
└─ Contract now in effect
  ↓
[STEP 4] CONTRACT MONITORING
├─ For fixed-term contracts:
│  ├─ Monitor end date approaching
│  ├─ Generate renewal reminders (30 days before)
│  └─ Prepare renewal/termination decision
├─ System generates reports:
│  ├─ Contracts expiring soon
│  ├─ Contract type distribution
│  └─ Compensation reporting
└─ Ongoing contract review
  ↓
[STEP 5] CONTRACT RENEWAL DECISION
├─ When contract end date approaches:
│  ├─ DECISION A: RENEW
│  │  ├─ Create new contract for next period
│  │  ├─ May update salary/terms
│  │  └─ Activate new contract
│  ├─ DECISION B: MODIFY
│  │  ├─ Update existing contract
│  │  ├─ Extend end date
│  │  ├─ Adjust terms/salary
│  │  └─ Notify employee
│  └─ DECISION C: TERMINATE
│     ├─ Mark contract as ENDED
│     ├─ Set employee status to TERMINATED
│     ├─ Trigger exit process
│     └─ Archive contract
└─ Decision recorded
  ↓
END - CONTRACT MANAGED
```

### Success Criteria

- ✅ Contract type selected appropriately
- ✅ Dates validated correctly
- ✅ Employee linked accurately
- ✅ Contract activated
- ✅ Renewal tracked

---

## APPROVAL DELEGATION PROCESS

### Process Flow

```text
START - APPROVER GOING UNAVAILABLE
  ↓
[STEP 1] APPROVER NEEDS TO DELEGATE
├─ Approver logs into system
├─ Navigates to delegation section
├─ Identifies reason for delegation:
│  ├─ Going on leave
│  ├─ Business trip
│  ├─ Medical leave
│  └─ Temporary unavailability
└─ Selects delegate
  ↓
[STEP 2] CREATE DELEGATION RECORD
├─ Approver (primary) selected
├─ Delegate (temporary approver) selected
├─ Set delegation period:
│  ├─ Start date (e.g., tomorrow)
│  ├─ End date (e.g., 2 weeks later)
│  └─ Validate start_date ≤ end_date
├─ Set status: ACTIVE
├─ Add optional remarks
└─ Create delegation record in APPROVAL_DELEGATES table
  ↓
[STEP 3] SYSTEM STORES DELEGATION
├─ Record stored in APPROVAL_DELEGATES
├─ Linked to primary approver
├─ Linked to delegate
├─ Date range stored
├─ System ready to use delegation
└─ Delegation active immediately
  ↓
[STEP 4] REQUESTS ROUTE TO DELEGATE
├─ New approval request arrives
├─ System identifies primary approver
├─ System checks for active delegations:
│  ├─ IF delegation active (today is within start/end dates):
│  │  ├─ Route request to DELEGATE instead
│  │  └─ Continue normal approval process
│  └─ IF no delegation active:
│     ├─ Route request to primary approver
│     └─ Continue normal approval process
├─ Delegate receives notification
├─ Delegate approves/rejects request
└─ Action recorded showing both primary and actual approver
  ↓
[STEP 5] DELEGATION ENDS
├─ End date reached
├─ System auto-deactivates delegation:
│  └─ Set status: INACTIVE
├─ Future requests route back to primary approver
├─ Delegate no longer receives requests
└─ Primary approver resumes authority
  ↓
[STEP 6] DELEGATION HISTORY MAINTAINED
├─ All delegations logged
├─ Audit trail shows:
│  ├─ Who delegated to whom
│  ├─ Date range of delegation
│  ├─ Requests approved during delegation
│  └─ Actual approver recorded
└─ Historical record for compliance
  ↓
END - DELEGATION MANAGED
```

### Success Criteria

- ✅ Delegation created with valid date range
- ✅ Requests route to delegate correctly
- ✅ Delegate can approve/reject
- ✅ Audit trail captures delegation details
- ✅ Delegation auto-expires on end date

---

## KEY PERFORMANCE INDICATORS

### HR Process Metrics

| KPI | Target | Measurement | Frequency |
|-----|--------|-------------|-----------|
| Leave Request Approval Time | < 2 days | Days from submission to approval | Weekly |
| Overtime Approval Time | < 1 day | Days from submission to approval | Weekly |
| Employee Onboarding Time | < 1 day | Days from hire to system ready | Monthly |
| Attendance Compliance | > 95% | % of employees with recorded attendance | Daily |
| Approval Success Rate | > 99% | % of workflow completions vs. failures | Weekly |
| System Uptime | > 99.5% | % of time system available | Monthly |
| Leave Balance Accuracy | 100% | % of correct leave calculations | Monthly |

### Business Process Efficiency

| Process | Current Cycle | Target Cycle | Improvement |
|---------|--------------|-------------|------------|
| Leave Approval | Manual email (3-5 days) | Automated (1-2 days) | 50-75% faster |
| Overtime Processing | Manual tracking (1 week) | Automated (1 day) | 85% faster |
| Attendance Recording | Manual entry (1 day) | Auto check-in/out (real-time) | 99% time savings |
| Contract Management | Manual files (1 hour) | Digital records (5 min) | 92% faster |

---

**Document:** Business Process Documentation  
**System:** AppNana HR Management System v0.0.1  
**Status:** UPDATED ✅  
**Last Updated:** December 3, 2025
