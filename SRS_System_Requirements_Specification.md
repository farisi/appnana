# SYSTEM REQUIREMENTS SPECIFICATION (SRS)

## AppNana HR Management System

**Version:** 1.0  
**Date:** December 3, 2025  
**Status:** UPDATED ✅

---

## TABLE OF CONTENTS

1. [Executive Summary](#executive-summary)
2. [System Overview](#system-overview)
3. [Functional Requirements](#functional-requirements)
4. [Non-Functional Requirements](#non-functional-requirements)
5. [System Constraints](#system-constraints)
6. [Assumptions and Dependencies](#assumptions-and-dependencies)
7. [Glossary](#glossary)
8. [Approval and Sign-Off](#approval-and-sign-off)

---

## EXECUTIVE SUMMARY

AppNana is a comprehensive Human Resource Management (HRM) system designed for organizations to centralize and automate HR operations. The system manages employee data, attendance tracking, leave management, overtime tracking, employment contracts, and sophisticated multi-level approval workflows with delegation support.

**Key Objectives:**

- Centralize employee information management
- Automate leave and overtime approval workflows
- Track and manage attendance with status verification
- Support role-based access control with granular permissions
- Enable multi-level sequential approval with delegation capabilities
- Support multiple languages (English and Indonesian)

---

## SYSTEM OVERVIEW

### 1.1 Purpose

AppNana provides a unified platform for:

- Employee Management: Maintain comprehensive employee records with personal and employment information
- HR Operations: Automate routine HR processes reducing manual workload
- Workflow Automation: Multi-level approval workflows with automatic routing
- Attendance Tracking: Daily check-in/check-out with status management
- Leave Management: Balance tracking, request submission, and approval workflow
- Overtime Management: Track overtime hours with conversion to leave balance
- Delegation Support: Allow temporary approval delegation when approvers are unavailable
- Multi-Language Support: English and Indonesian interfaces for global workforce

### 1.2 Scope

**In Scope:**

- User authentication with role-based access control
- Employee master data management
- Organizational structure (departments, positions, hierarchy)
- Employment contract tracking with multiple contract types
- Daily attendance recording and verification
- Leave balance management and leave request workflow
- Overtime tracking and approval
- Multi-step approval workflows with configurable flows
- Approver delegation management
- Department-wise approver configuration
- Audit trail for approval actions
- Multi-language user interface

### 1.3 System Stakeholders

| Stakeholder | Role | Requirements |
|------------|------|--------------|
| HR Manager | System Administrator | Full system access, user management, approver setup |
| Department Manager | Approver Level 1 | Approve leave/overtime requests from team |
| General Manager | Approver Level 2 | Secondary approval for departmental requests |
| Director | Approver Level 3 | Final approval for high-level requests |
| Employee | End User | Submit requests, check balance, view history |
| System Admin | Technical Support | System maintenance, monitoring, backup |

### 1.4 Technical Architecture

**Technology Stack:**

- **Backend Framework:** Spring Boot 3.5.5
- **Language:** Java 21 SE-21 LTS
- **Database:** PostgreSQL 15+
- **ORM:** Hibernate with Spring Data JPA
- **Query Framework:** JOOQ (for complex queries)
- **Template Engine:** Thymeleaf (MVC rendering)
- **Authentication:** Spring Security
- **Build Tool:** Maven 3.8+
- **Database Migration:** Flyway (versioned schema management)
- **UI Framework:** Responsive Bootstrap-compatible design

---

## FUNCTIONAL REQUIREMENTS

### 2.1 User Management and Authentication

**FR1.1 - User Registration**

- System shall support user registration with email, name, and password
- Each user email must be globally unique
- Password must be encrypted using BCrypt algorithm

**FR1.2 - Role-Based Access Control (RBAC)**

- System supports role-based access through Groups and Permissions
- Users can be assigned to multiple groups
- Groups can have multiple permissions
- Users can have individual permissions in addition to group permissions

**FR1.3 - Password Management**

- System tracks password expiry date (credentials_expired_at)
- Expired credentials prevent login
- Password can be changed by user or reset by administrator

### 2.2 Employee Management

**FR2.1 - Employee Record**

- System shall maintain employee records including:
  - Full name (required)
  - National ID (NIK) - unique, required
  - Gender (MALE/FEMALE - required)
  - Date of birth
  - Email (unique, optional)
  - Phone number, Address
  - Employee status (ACTIVE, INACTIVE, PROBATION, TERMINATED)
  - Join date
  - Links to user account, department, and position

**FR2.2 - Employee Status Management**

- Employee status restricted to: PROBATION, ACTIVE, INACTIVE, TERMINATED

**FR2.3 - Employee Search**

- System supports searching by: NIK, name, department, position, email

### 2.3 Organizational Structure

**FR3.1 - Department Management**

- System supports multiple departments with unique names
- Each department can have manager (link to employee)
- Multiple employees can belong to single department

**FR3.2 - Position Management**

- System maintains catalog of positions
- Each position has unique name and hierarchical level
- Multiple employees can have same position

**FR3.3 - Department-Approver Mapping**

- HR can configure approvers for departments at different levels
- Department approver records store department, employee (approver), level, and active status

### 2.4 Employment Contract Management

**FR4.1 - Contract Types**

- System supports four contract types:
  - PERMANENT: Indefinite employment, full benefits
  - CONTRACT: Fixed-term employment, limited benefits
  - INTERNSHIP: Training period, minimal benefits
  - FREELANCE: Project-based engagement

**FR4.2 - Contract Data**

- Each contract records: employee, contract type, start date, end date (optional), salary

**FR4.3 - Contract Lifecycle**

- Contracts can be created, viewed, updated
- When employee deleted, associated contracts cascade delete

### 2.5 Attendance Management

**FR5.1 - Attendance Recording**

- System records: check-in time, check-out time, attendance date, employee reference, working hours

**FR5.2 - Attendance Status**

- HR/Manager can assign status: PRESENT, ABSENT, SICK_LEAVE, ANNUAL_LEAVE, BUSINESS_TRIP

**FR5.3 - Attendance Verification**

- One attendance record per employee per day (unique constraint)
- Attendance records can be updated/corrected after creation
- HR can manually add attendance records

### 2.6 Leave Management

**FR6.1 - Leave Balance Tracking**

- System maintains leave balance per employee per fiscal year
- Leave balance includes: total entitlement, used leave, remaining leave (calculated)

**FR6.2 - Leave Request Submission**

- Employee can submit leave request with: start date, end date, leave type, reason (optional)
- Total days auto-calculated by system

**FR6.3 - Leave Balance Validation**

- System validates: start date ≤ end date, no overlapping requests, sufficient balance
- If insufficient balance, request rejected

**FR6.4 - Leave Request Status**

- Leave request tracks: PENDING, APPROVED, REJECTED, RETURNED

**FR6.5 - Leave Balance Update**

- Upon approval:
  - used_leave incremented by total_days
  - remaining_leave recalculated
  - Attendance records created for leave days
  - Attendance status set to ANNUAL_LEAVE

### 2.7 Overtime Management

**FR7.1 - Overtime Tracking**

- System tracks: overtime date, hours worked, reason, approval status, converted leave hours

**FR7.2 - Overtime Approval**

- Department manager must approve overtime requests
- Approval tracks: action taken (APPROVE/REJECT), timestamp, remarks

**FR7.3 - Overtime Conversion**

- Upon approval:
  - System calculates leave conversion (e.g., 50% conversion rate)
  - Converted hours added to employee's leave balance
  - Conversion record maintained for audit

### 2.8 Approval Workflow System

**FR8.1 - Approval Flow Definition**

- HR can define approval flows with: flow name (unique), entity type (type of entity being approved), sequential steps

**FR8.2 - Approval Steps**

- Each step defines: step order, role requirement, assigned approver employee, optional delegate employee, description

**FR8.3 - Approval Instance Tracking**

- When request submitted, system creates approval instance:
  - References approval flow and entity being approved
  - Tracks current step and overall status (PENDING, APPROVED, REJECTED)

**FR8.4 - Approval Actions**

- Each approver action recorded: instance reference, step order, assigned/actual approver, action taken (APPROVE/REJECT/RETURN), remarks, timestamp

**FR8.5 - Multi-Level Approval Flow**

- Requests progress sequentially through steps
- Each approver can: APPROVE (move to next step), REJECT (terminate), RETURN (send back to requester)

**FR8.6 - Approval Delegation**

- Approver can temporarily delegate authority: specify date range, select delegate employee, mark active
- During delegation: notifications sent to delegate, delegate takes action, history records both approvers

**FR8.7 - Delegation Auto-Activation**

- System automatically checks for active delegations during approval routing
- If delegation active → route to delegate; if not → route to original approver

**FR8.8 - Approval History and Audit**

- Complete audit trail maintained: who made decision, what decision, when, why, which step

---

## NON-FUNCTIONAL REQUIREMENTS

### 3.1 Performance Requirements

**NFR1.1 - Response Time**

- Page load time < 2 seconds for normal operations
- Database queries complete within 1.5 seconds
- Attendance lookup < 100ms
- Leave balance calculation < 50ms

**NFR1.2 - Concurrent Users**

- System shall support minimum 100 concurrent users
- HikariCP connection pooling optimized
- JDBC batch size: 15 records
- Query plan cache size: 4,096 entries

**NFR1.3 - Query Optimization**

- Lazy loading enabled for relationships
- N+1 query prevention via fetch strategies
- Default batch fetch size: 50 entities

### 3.2 Scalability Requirements

**NFR2.1 - Data Volume**

- Support minimum 10,000 employees
- Support 5 years of attendance records (~1.8M records)
- Support 100,000 leave requests

**NFR2.2 - Horizontal Scaling**

- Stateless application design (can run on multiple instances)
- Load balancing support via external load balancer

### 3.3 Security Requirements

**NFR3.1 - Authentication & Authorization**

- Passwords encrypted using BCrypt with salt
- Password expiry enforcement
- Role-based access control on all modules
- Session timeout on inactivity

**NFR3.2 - Data Protection**

- SQL injection prevention via parameterized queries
- CSRF token validation on state-changing operations
- Input validation on all user inputs
- XSS prevention via template escaping

**NFR3.3 - Audit & Compliance**

- Complete audit trail for approval actions
- Approval history immutable (append-only)
- Timestamp tracking on all records

**NFR3.4 - Database Integrity**

- Foreign key constraints with CASCADE/RESTRICT policies
- Check constraints for enum fields
- Unique constraints on business keys
- NOT NULL constraints on required fields

### 3.4 Availability Requirements

**NFR4.1 - System Uptime**

- Target availability: 99.5% uptime during business hours
- Health monitoring via Spring Boot Actuator

**NFR4.2 - Database Reliability**

- Flyway database migration with version control
- Schema validation on startup
- Clean database option disabled (data protection)

### 3.5 Usability Requirements

**NFR5.1 - Multi-Language Support**

- System supports English and Indonesian
- Language selection per user session
- Resource bundles for messages, menus, tables
- Date/time formatting per locale

**NFR5.2 - User Interface**

- Responsive web design (mobile-friendly)
- Thymeleaf templates for server-side rendering
- Accessibility standards compliance target

---

## SYSTEM CONSTRAINTS

### 4.1 Technical Constraints

- Database: PostgreSQL 15+ only
- Java Version: Minimum Java 21 SE-21 LTS required
- Spring Boot: Version 3.5.5 locked
- Browser: Modern browsers supporting HTML5, CSS3, JavaScript ES6+
- Network: HTTPS/TLS 1.2+ for all communications

### 4.2 Business Constraints

- Working Hours: Assumes standard Monday-Friday work week
- Fiscal Year: Defaults to calendar year (Jan-Dec)
- Approval Workflow: Sequential only (no parallel approvals in current version)
- Approvers: Must be active employees with user account

---

## ASSUMPTIONS AND DEPENDENCIES

### 5.1 Assumptions

- All users have valid email addresses
- Employee NIK is immutable and unique
- Departments and positions are pre-configured by HR
- Employees work standard Monday-Friday schedule
- Fiscal year matches calendar year
- Database connectivity is reliable

### 5.2 Dependencies

- PostgreSQL 15+ database availability
- Java 21 runtime environment
- Network connectivity for browser access

---

## GLOSSARY

| Term | Definition |
|------|-----------|
| NIK | National Identity Number - unique employee identifier |
| RBAC | Role-Based Access Control - permission model based on roles |
| JPA | Java Persistence API - ORM standard |
| JOOQ | Java Object Oriented Querying - type-safe query builder |
| Flyway | Database migration tool for schema versioning |
| Cascade | Foreign key action to automatically delete related records |
| Restrict | Foreign key action preventing deletion if related records exist |
| Delegation | Temporary transfer of approval authority to another approver |
| Audit Trail | Complete record of all actions and decisions |

---

**Document:** System Requirements Specification  
**System:** AppNana HR Management System v0.0.1  
**Status:** UPDATED ✅  
**Last Updated:** December 3, 2025
