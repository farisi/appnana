package net.sf.hannah.appnana.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.ApprovalStatus;

@Entity
@Table(name = "overtimes")
public class Overtime extends LargeEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Employee employee;

    private LocalDate overtimeDate;
    private Float convertedLeave;

    @Enumerated(EnumType.STRING)
    private ApprovalStatus approvalStatus;

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public LocalDate getOvertimeDate() {
        return overtimeDate;
    }

    public void setOvertimeDate(LocalDate overtimeDate) {
        this.overtimeDate = overtimeDate;
    }

    public Float getConvertedLeave() {
        return convertedLeave;
    }

    public void setConvertedLeave(Float convertedLeave) {
        this.convertedLeave = convertedLeave;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Overtime{");
        sb.append("id=").append(getId());
        sb.append(", employee=").append(employee);
        sb.append(", overtimeDate=").append(overtimeDate);
        sb.append(", convertedLeave=").append(convertedLeave);
        sb.append(", approvalStatus=").append(approvalStatus);
        sb.append('}');
        return sb.toString();
    }

}
