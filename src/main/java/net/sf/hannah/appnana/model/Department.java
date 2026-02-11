package net.sf.hannah.appnana.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "departments")
public final class Department extends LargeEntity {

    @Column(unique = true, length = 40)
    private String name;

    @Column(name = "description")
    private String desc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_employee_id")
    private Employee headDeparment;

    public Department() {
    }

    public Department(String name, String desc) {
        setName(name);
        setDesc(desc);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Department{");
        sb.append("id=").append(getId());
        sb.append(", name=").append(getName());
        sb.append(", desc=").append(getDesc());
        sb.append(", createdAt=").append(getCreatedAt());
        sb.append(", updatedAt=").append(getUpdatedAt());
        sb.append("}");
        return sb.toString();
    }

    public Employee getHeadDeparment() {
        return headDeparment;
    }

    public void setHeadDeparment(Employee headDeparment) {
        this.headDeparment = headDeparment;
    }

}
