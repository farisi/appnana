package net.sf.hannah.appnana.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "leave_balance")
public class LeaveBalance extends LargeEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Employee employee;

    private Short year;

    @Column(name = "total_entitlement")
    private Float totalEntitlement;

    @Column(name = "used_leave")
    private Float usedLeave;

    @Column(name = "remain_leave")
    private Float remainLeave;

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Short getYear() {
        return year;
    }

    public void setYear(Short year) {
        this.year = year;
    }

    public Float getTotalEntitlement() {
        return totalEntitlement;
    }

    public void setTotalEntitlement(Float totalEntitlement) {
        this.totalEntitlement = totalEntitlement;
    }

    public Float getUsedLeave() {
        return usedLeave;
    }

    public void setUsedLeave(Float usedLeave) {
        this.usedLeave = usedLeave;
    }

    public Float getRemainLeave() {
        return remainLeave;
    }

    public void setRemainLeave(Float remainLeave) {
        this.remainLeave = remainLeave;
    }
}
