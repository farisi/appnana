# 📡 APPROVAL SYSTEM - REST API & POSTMAN EXAMPLES

**Document Version:** 1.0  
**Last Updated:** December 13, 2025  
**Purpose:** REST API examples untuk testing Approval System dengan cURL dan Postman

---

## 📋 TABLE OF CONTENTS

1. [Base Configuration](#base-configuration)
2. [Setup Approval Flow](#setup-approval-flow)
3. [Submit Leave Request](#submit-leave-request)
4. [Approval Actions](#approval-actions)
5. [Delegation Management](#delegation-management)
6. [Query & Reporting](#query--reporting)
7. [Postman Collection Import](#postman-collection-import)

---

## 🔧 BASE CONFIGURATION

### Server Details

```
Base URL: http://localhost:8080
Content-Type: application/json
Authentication: Session-based (after login)
```

### Login First (Required)

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=roni@company.com&password=password123"
```

**Note:** Replace email & password with actual user credentials.

---

## 🏗️ SETUP APPROVAL FLOW

### 1. Create Approval Flow Template

**Endpoint:** `POST /api/approval-flows`

**cURL:**

```bash
curl -X POST http://localhost:8080/api/approval-flows \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id" \
  -d '{
    "flowName": "LEAVE_REQUEST_APPROVAL",
    "entityType": "LEAVE_REQUEST",
    "description": "Multi-step approval workflow untuk leave requests: Manager → HR → Director"
  }'
```

**JavaScript (Fetch):**

```javascript
const response = await fetch('http://localhost:8080/api/approval-flows', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  credentials: 'include',
  body: JSON.stringify({
    flowName: 'LEAVE_REQUEST_APPROVAL',
    entityType: 'LEAVE_REQUEST',
    description: 'Multi-step approval workflow untuk leave requests'
  })
});

const data = await response.json();
console.log('Flow created:', data);
```

**Expected Response (201):**

```json
{
  "id": 1,
  "flowName": "LEAVE_REQUEST_APPROVAL",
  "entityType": "LEAVE_REQUEST",
  "description": "Multi-step approval workflow untuk leave requests",
  "createdAt": "2025-12-13T10:00:00",
  "steps": []
}
```

---

### 2. Create Approval Step - Manager

**Endpoint:** `POST /api/approval-flows/{flowId}/steps`

**cURL:**

```bash
curl -X POST http://localhost:8080/api/approval-flows/1/steps \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id" \
  -d '{
    "stepOrder": 1,
    "role": "MANAGER",
    "description": "Manager mereview dan approve/reject leave request",
    "approverId": 5,
    "delegateId": null
  }'
```

**Expected Response (201):**

```json
{
  "id": 1,
  "flowId": 1,
  "stepOrder": 1,
  "role": "MANAGER",
  "description": "Manager mereview dan approve/reject leave request",
  "approverId": 5,
  "delegateId": null,
  "createdAt": "2025-12-13T10:05:00"
}
```

---

### 3. Create Approval Step - HR

**cURL:**

```bash
curl -X POST http://localhost:8080/api/approval-flows/1/steps \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id" \
  -d '{
    "stepOrder": 2,
    "role": "HR",
    "description": "HR verifikasi leave balance dan kebijakan",
    "approverId": 8,
    "delegateId": null
  }'
```

---

### 4. Create Approval Step - Director

**cURL:**

```bash
curl -X POST http://localhost:8080/api/approval-flows/1/steps \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id" \
  -d '{
    "stepOrder": 3,
    "role": "DIRECTOR",
    "description": "Director memberikan approval final",
    "approverId": 2,
    "delegateId": null
  }'
```

---

### 5. Get Approval Flow Details

**Endpoint:** `GET /api/approval-flows/{flowId}`

**cURL:**

```bash
curl -X GET http://localhost:8080/api/approval-flows/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id"
```

**Expected Response:**

```json
{
  "id": 1,
  "flowName": "LEAVE_REQUEST_APPROVAL",
  "entityType": "LEAVE_REQUEST",
  "description": "Multi-step approval workflow untuk leave requests",
  "createdAt": "2025-12-13T10:00:00",
  "steps": [
    {
      "id": 1,
      "stepOrder": 1,
      "role": "MANAGER",
      "approverId": 5,
      "description": "Manager mereview dan approve/reject leave request"
    },
    {
      "id": 2,
      "stepOrder": 2,
      "role": "HR",
      "approverId": 8,
      "description": "HR verifikasi leave balance dan kebijakan"
    },
    {
      "id": 3,
      "stepOrder": 3,
      "role": "DIRECTOR",
      "approverId": 2,
      "description": "Director memberikan approval final"
    }
  ]
}
```

---

## 📝 SUBMIT LEAVE REQUEST

### Endpoint: `POST /leaves/request`

**Note:** This creates both LeaveRequest and ApprovalInstance

**cURL (Employee: Budi submitting):**

```bash
curl -X POST http://localhost:8080/leaves/request \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -b "JSESSIONID=your_session_id" \
  -d 'employeeId=1&startDate=2025-12-20&endDate=2025-12-27&leaveType=ANNUAL_LEAVE'
```

**Expected Response (Redirect to list):**

- Status: 303 See Other
- Redirect to: `/leaves/request`
- Flash message: "Leave request submitted successfully"

**Form Data Alternative:**

```json
{
  "employeeId": 1,
  "startDate": "2025-12-20",
  "endDate": "2025-12-27",
  "leaveType": "ANNUAL_LEAVE"
}
```

### What Happens Behind the Scenes

```
1. LeaveRequest created with status = IN_PROGRESS
2. ApprovalInstance created with currentStep = 1, status = IN_PROGRESS
3. Manager (step 1 approver) notified
```

---

## ✅ APPROVAL ACTIONS

### 1. Manager Approves - Step 1

**Endpoint:** `POST /approvals/action`

**cURL (Manager: Roni approves):**

```bash
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=roni_session_id" \
  -d '{
    "instanceId": 1,
    "stepOrder": 1,
    "assignedApproverId": 5,
    "actualApproverId": 5,
    "action": "APPROVED",
    "note": "OK, sesuai dengan rencana tim. Tidak ada conflict."
  }'
```

**Expected Response (200):**

```json
{
  "success": true,
  "message": "Approval action recorded. Moving to next step.",
  "instanceId": 1,
  "nextStep": 2,
  "nextApprover": {
    "id": 8,
    "fullName": "Maya Sari"
  }
}
```

**Database Changes:**

- ✅ ApprovalHistory record created for Step 1
- ✅ ApprovalInstance.currentStep updated to 2
- ✅ ApprovalInstance.status remains IN_PROGRESS
- ✅ Manager notified via email/system notification

---

### 2. HR Reviews & Approves - Step 2

**Endpoint:** `POST /approvals/action`

**cURL (HR: Maya approves):**

```bash
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=maya_session_id" \
  -d '{
    "instanceId": 1,
    "stepOrder": 2,
    "assignedApproverId": 8,
    "actualApproverId": 8,
    "action": "APPROVED",
    "note": "Leave balance verified. Employee has 12 days available, requesting 8 days. No conflicts."
  }'
```

**Expected Response (200):**

```json
{
  "success": true,
  "message": "Approval action recorded. Moving to next step.",
  "instanceId": 1,
  "nextStep": 3,
  "nextApprover": {
    "id": 2,
    "fullName": "Siti Wahyuni"
  }
}
```

---

### 3. Director Final Approval - Step 3

**Endpoint:** `POST /approvals/action`

**cURL (Director: Siti approves - FINAL):**

```bash
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=siti_session_id" \
  -d '{
    "instanceId": 1,
    "stepOrder": 3,
    "assignedApproverId": 2,
    "actualApproverId": 2,
    "action": "APPROVED",
    "note": "Approved. Enjoy your leave break."
  }'
```

**Expected Response (200):**

```json
{
  "success": true,
  "message": "Workflow complete! Leave request APPROVED.",
  "instanceId": 1,
  "workflowStatus": "APPROVED",
  "leaveRequestStatus": "APPROVED"
}
```

**Database Changes:**

- ✅ ApprovalHistory record created for Step 3
- ✅ ApprovalInstance.status updated to APPROVED
- ✅ LeaveRequest.status updated to APPROVED
- ✅ Employee notified of final approval
- ✅ Leave balance automatically updated

---

### 4. Manager Rejects - Step 1

**Endpoint:** `POST /approvals/action`

**cURL (Manager rejects):**

```bash
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=roni_session_id" \
  -d '{
    "instanceId": 2,
    "stepOrder": 1,
    "assignedApproverId": 5,
    "actualApproverId": 5,
    "action": "REJECTED",
    "note": "Tidak disetujui. Tim sedang mengerjakan project critical. Reschedule untuk Q1 2026."
  }'
```

**Expected Response (200):**

```json
{
  "success": true,
  "message": "Workflow terminated. Leave request REJECTED.",
  "instanceId": 2,
  "workflowStatus": "REJECTED",
  "leaveRequestStatus": "REJECTED"
}
```

**Database Changes:**

- ✅ ApprovalHistory record created with REJECTED action
- ✅ ApprovalInstance.status updated to REJECTED
- ✅ LeaveRequest.status updated to REJECTED
- ✅ Workflow ends (no further steps)
- ✅ Employee notified of rejection

---

## 👥 DELEGATION MANAGEMENT

### 1. Create Delegation

**Endpoint:** `POST /approvals/delegates`

**Scenario:** Maya (HR Manager) delegates to Eka for Dec 14-20

**cURL:**

```bash
curl -X POST http://localhost:8080/approvals/delegates \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=admin_session_id" \
  -d '{
    "approverId": 8,
    "delegateId": 4,
    "startDate": "2025-12-14",
    "endDate": "2025-12-20",
    "isActive": true
  }'
```

**Expected Response (201):**

```json
{
  "id": 1,
  "approverId": 8,
  "approverName": "Maya Sari",
  "delegateId": 4,
  "delegateName": "Eka Putri",
  "startDate": "2025-12-14",
  "endDate": "2025-12-20",
  "isActive": true,
  "createdAt": "2025-12-13T10:00:00"
}
```

---

### 2. List Active Delegations

**Endpoint:** `GET /approvals/delegates`

**cURL:**

```bash
curl -X GET http://localhost:8080/approvals/delegates \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id"
```

**Expected Response:**

```json
{
  "content": [
    {
      "id": 1,
      "approverId": 8,
      "approverName": "Maya Sari",
      "delegateId": 4,
      "delegateName": "Eka Putri",
      "startDate": "2025-12-14",
      "endDate": "2025-12-20",
      "isActive": true,
      "createdAt": "2025-12-13T10:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0
}
```

---

### 3. Update Delegation

**Endpoint:** `PUT /approvals/delegates/{id}`

**Scenario:** Extend delegation period

**cURL:**

```bash
curl -X PUT http://localhost:8080/approvals/delegates/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=admin_session_id" \
  -d '{
    "endDate": "2025-12-31",
    "isActive": true
  }'
```

---

### 4. Deactivate Delegation

**Endpoint:** `PUT /approvals/delegates/{id}`

**cURL:**

```bash
curl -X PUT http://localhost:8080/approvals/delegates/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=admin_session_id" \
  -d '{
    "isActive": false
  }'
```

---

## 📊 QUERY & REPORTING

### 1. Get Approval Instance Details

**Endpoint:** `GET /approvals/instances/{id}`

**cURL:**

```bash
curl -X GET http://localhost:8080/approvals/instances/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id"
```

**Expected Response:**

```json
{
  "id": 1,
  "flowName": "LEAVE_REQUEST_APPROVAL",
  "entityId": 1,
  "currentStep": 3,
  "totalSteps": 3,
  "status": "APPROVED",
  "createdAt": "2025-12-13T10:00:00",
  "updatedAt": "2025-12-13T16:45:00"
}
```

---

### 2. Get Complete Approval History

**Endpoint:** `GET /approvals/history/instance/{instanceId}`

**cURL:**

```bash
curl -X GET http://localhost:8080/approvals/history/instance/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id"
```

**Expected Response:**

```json
[
  {
    "id": 1,
    "stepOrder": 1,
    "assignedApprover": {
      "id": 5,
      "name": "Roni Wijaya"
    },
    "actualApprover": {
      "id": 5,
      "name": "Roni Wijaya"
    },
    "action": "APPROVED",
    "note": "OK, sesuai dengan rencana tim.",
    "respondedAt": "2025-12-13T14:00:00"
  },
  {
    "id": 2,
    "stepOrder": 2,
    "assignedApprover": {
      "id": 8,
      "name": "Maya Sari"
    },
    "actualApprover": {
      "id": 8,
      "name": "Maya Sari"
    },
    "action": "APPROVED",
    "note": "Leave balance OK. No conflicts.",
    "respondedAt": "2025-12-13T15:30:00"
  },
  {
    "id": 3,
    "stepOrder": 3,
    "assignedApprover": {
      "id": 2,
      "name": "Siti Wahyuni"
    },
    "actualApprover": {
      "id": 2,
      "name": "Siti Wahyuni"
    },
    "action": "APPROVED",
    "note": "Approved. Enjoy your leave.",
    "respondedAt": "2025-12-13T16:45:00"
  }
]
```

---

### 3. Get Pending Approvals for Current User

**Endpoint:** `GET /approvals/pending`

**cURL (Roni accessing his pending approvals):**

```bash
curl -X GET http://localhost:8080/approvals/pending \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=roni_session_id"
```

**Expected Response:**

```json
{
  "content": [
    {
      "instanceId": 2,
      "entityId": 3,
      "flowName": "LEAVE_REQUEST_APPROVAL",
      "currentStep": 1,
      "stepDescription": "Manager mereview dan approve/reject leave request",
      "employee": {
        "id": 6,
        "name": "Lisa Susanti"
      },
      "startDate": "2025-12-25",
      "endDate": "2025-12-26",
      "totalDays": 2,
      "submittedAt": "2025-12-12T10:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0
}
```

---

### 4. Get Approval Statistics

**Endpoint:** `GET /approvals/statistics`

**cURL:**

```bash
curl -X GET http://localhost:8080/approvals/statistics \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=your_session_id"
```

**Expected Response:**

```json
{
  "totalApprovals": 5,
  "approvedCount": 3,
  "rejectedCount": 1,
  "pendingCount": 1,
  "averageApprovalTime": 120,
  "approvalRateByStep": {
    "step1": 95.5,
    "step2": 90.2,
    "step3": 85.0
  }
}
```

---

## 📮 POSTMAN COLLECTION IMPORT

### Create Postman Environment Variables

```json
{
  "id": "approval-test-env",
  "name": "AppNana Approval System",
  "values": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080",
      "enabled": true
    },
    {
      "key": "session_id",
      "value": "JSESSIONID_VALUE_HERE",
      "enabled": true
    },
    {
      "key": "flowId",
      "value": "1",
      "enabled": true
    },
    {
      "key": "instanceId",
      "value": "1",
      "enabled": true
    }
  ]
}
```

### Postman Collection JSON

```json
{
  "info": {
    "name": "AppNana Approval System",
    "description": "API endpoints for testing approval workflows",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "auth": {
    "type": "cookie",
    "cookie": [
      {
        "key": "JSESSIONID",
        "value": "{{session_id}}",
        "domain": "localhost",
        "path": "/"
      }
    ]
  },
  "item": [
    {
      "name": "1. Setup Flow",
      "item": [
        {
          "name": "Create Flow",
          "request": {
            "method": "POST",
            "url": {
              "raw": "{{baseUrl}}/api/approval-flows",
              "host": ["{{baseUrl}}"],
              "path": ["api", "approval-flows"]
            },
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"flowName\": \"LEAVE_REQUEST_APPROVAL\",\n  \"entityType\": \"LEAVE_REQUEST\",\n  \"description\": \"Multi-step approval workflow untuk leave requests\"\n}"
            }
          }
        }
      ]
    },
    {
      "name": "2. Submit Request",
      "item": [
        {
          "name": "Submit Leave Request",
          "request": {
            "method": "POST",
            "url": {
              "raw": "{{baseUrl}}/leaves/request",
              "host": ["{{baseUrl}}"],
              "path": ["leaves", "request"]
            },
            "header": [
              {
                "key": "Content-Type",
                "value": "application/x-www-form-urlencoded"
              }
            ],
            "body": {
              "mode": "urlencoded",
              "urlencoded": [
                {
                  "key": "employeeId",
                  "value": "1"
                },
                {
                  "key": "startDate",
                  "value": "2025-12-20"
                },
                {
                  "key": "endDate",
                  "value": "2025-12-27"
                },
                {
                  "key": "leaveType",
                  "value": "ANNUAL_LEAVE"
                }
              ]
            }
          }
        }
      ]
    },
    {
      "name": "3. Approvals",
      "item": [
        {
          "name": "Manager Approves",
          "request": {
            "method": "POST",
            "url": {
              "raw": "{{baseUrl}}/approvals/action",
              "host": ["{{baseUrl}}"],
              "path": ["approvals", "action"]
            },
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"instanceId\": \"{{instanceId}}\",\n  \"stepOrder\": 1,\n  \"assignedApproverId\": 5,\n  \"actualApproverId\": 5,\n  \"action\": \"APPROVED\",\n  \"note\": \"OK, sesuai dengan rencana tim.\"\n}"
            }
          }
        },
        {
          "name": "HR Approves",
          "request": {
            "method": "POST",
            "url": {
              "raw": "{{baseUrl}}/approvals/action",
              "host": ["{{baseUrl}}"],
              "path": ["approvals", "action"]
            },
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"instanceId\": \"{{instanceId}}\",\n  \"stepOrder\": 2,\n  \"assignedApproverId\": 8,\n  \"actualApproverId\": 8,\n  \"action\": \"APPROVED\",\n  \"note\": \"Leave balance OK. No conflicts.\"\n}"
            }
          }
        }
      ]
    }
  ]
}
```

---

## 🚀 QUICK START GUIDE

### Step 1: Setup Approval Flow (One-time)

```bash
# Login as admin
curl -X POST http://localhost:8080/auth/login \
  -d "email=admin@company.com&password=password"

# Create flow
curl -X POST http://localhost:8080/api/approval-flows \
  -H "Content-Type: application/json" \
  -d '{"flowName":"LEAVE_REQUEST_APPROVAL","entityType":"LEAVE_REQUEST"}'

# Create steps (1, 2, 3)
# (see examples above)
```

### Step 2: Submit Leave Request

```bash
# Login as employee (Budi)
curl -X POST http://localhost:8080/auth/login \
  -d "email=budi@company.com&password=password"

# Submit leave
curl -X POST http://localhost:8080/leaves/request \
  -d "employeeId=1&startDate=2025-12-20&endDate=2025-12-27"
```

### Step 3: Approve (Manager)

```bash
# Login as manager (Roni)
curl -X POST http://localhost:8080/auth/login \
  -d "email=roni@company.com&password=password"

# Approve
curl -X POST http://localhost:8080/approvals/action \
  -H "Content-Type: application/json" \
  -d '{"instanceId":1,"stepOrder":1,"action":"APPROVED"}'
```

### Step 4: Verify

```bash
# Get approval history
curl -X GET http://localhost:8080/approvals/history/instance/1
```

---

## ✅ TESTING CHECKLIST

- [ ] Setup approval flow with 3 steps
- [ ] Create leave request
- [ ] Manager approval - check instance status
- [ ] HR approval - check instance moved to step 3
- [ ] Director approval - check workflow complete
- [ ] Verify approval history has 3 records
- [ ] Test delegation (setup + approval with delegate)
- [ ] Test rejection (manager rejects, workflow ends)
- [ ] Check leave balance updated after approval
- [ ] Verify email notifications sent

---

**Ready to test the Approval System!** 🎉
