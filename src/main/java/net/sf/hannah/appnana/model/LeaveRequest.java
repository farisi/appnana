package net.sf.hannah.appnana.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.etc.AttendanceStatus;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest extends LargeEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Employee employee;

    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalDays;
    @Enumerated(EnumType.STRING)
    private AttendanceStatus leaveType;
    @Enumerated(EnumType.STRING)
    private ApprovalStatus status;

    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(Long totalDays) {
        this.totalDays = totalDays;
    }

    public AttendanceStatus getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(AttendanceStatus leaveType) {
        this.leaveType = leaveType;
    }

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("LeaveRequest{");
        sb.append("id=").append(getId());
        sb.append(", employee=").append(employee);
        sb.append(", startDate=").append(startDate);
        sb.append(", endDate=").append(endDate);
        sb.append(", totalDays=").append(totalDays);
        sb.append(", leaveType=").append(leaveType);
        sb.append(", status=").append(status);
        sb.append('}');
        return sb.toString();
    }

}
