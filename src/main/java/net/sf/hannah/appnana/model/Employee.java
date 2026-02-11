package net.sf.hannah.appnana.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.EmployeeStatus;
import net.sf.hannah.appnana.etc.MaritalStatus;
import net.sf.hannah.appnana.etc.Sex;

@Entity
@Table(name = "employees")
public final class Employee extends LargeEntity {

    @Column(length = 40)
    private String fullname;

    @Column(length = 16, unique = true)
    private String nik;

    @Enumerated(EnumType.STRING)
    @Column(length = 6)
    private Sex sex;

    @Column(length = 40)
    private String birthplace;

    @Column(name = "date_of_birth")
    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", length = 10)
    private MaritalStatus maritalStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "employee_status", length = 14)
    private EmployeeStatus employeeStatus;

    @Column(length = 80, unique = true)
    private String email;

    @Column(length = 15)
    private String phone;
    private String address;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private Position position;

    @OneToMany(mappedBy = "employee")
    private List<Contract> contracts = new ArrayList<>();

    @Column(name = "join_at")
    private LocalDate joinAt;

    @Column(name = "presence_number", unique = true)
    private Short presenceNumber;

    public Employee() {
    }

    public Employee(String fullname, String nik, Sex sex, String birthplace, LocalDate dob, MaritalStatus maritalStatus, EmployeeStatus employeeStatus, String presentCode, String email, String phone, String address, LocalDate joinAt) {
        setFullname(fullname);
        setNik(nik);
        setSex(sex);
        setDob(dob);
        setBirthplace(birthplace);
        setMaritalStatus(maritalStatus);
        setEmployeeStatus(employeeStatus);
        setEmail(email);
        setPhone(phone);
        setAddress(address);
        setJoinAt(joinAt);
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public String getBirthplace() {
        return birthplace;
    }

    public void setBirthplace(String birthplace) {
        this.birthplace = birthplace;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public MaritalStatus getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(MaritalStatus maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public EmployeeStatus getEmployeeStatus() {
        return employeeStatus;
    }

    public void setEmployeeStatus(EmployeeStatus employeeStatus) {
        this.employeeStatus = employeeStatus;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public LocalDate getJoinAt() {
        return joinAt;
    }

    public void setJoinAt(LocalDate joinAt) {
        this.joinAt = joinAt;
    }

    public List<Contract> getContracts() {
        return contracts;
    }

    public void addContract(Contract contract) {
        if (contract.isNew()) {
            getContracts().add(contract);
        }
    }

    public Contract getContract(LocalDate startDate) {
        return getContract(startDate, false);
    }

    public Contract getContract(LocalDate startDate, boolean ignoreNew) {
        for (Contract c : getContracts()) {
            LocalDate start = c.getStartDate();
            if (start != null && start.equals(startDate)) {
                if (!ignoreNew || c.isNew()) {
                    return c;
                }
            }
        }
        return null;
    }

    public Short getPresenceNumber() {
        return presenceNumber;
    }

    public void setPresenceNumber(Short presenceNumber) {
        this.presenceNumber = presenceNumber;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Employee{");
        sb.append("id=").append(getId());
        sb.append(",fullname=").append(fullname);
        sb.append(", nik=").append(nik);
        sb.append(", sex=").append(sex);
        sb.append(", maritalStatus=").append(maritalStatus);
        sb.append(", employeeStatus=").append(employeeStatus);
        sb.append(", email=").append(email);
        sb.append(", phone=").append(phone);
        sb.append(", address=").append(address);
        sb.append(", joinAt=").append(joinAt);
        sb.append("presenceNumber").append(presenceNumber);
        sb.append(", createdAt=").append(getCreatedAt());
        sb.append(", updatedAt").append(getUpdatedAt());
        sb.append('}');
        return sb.toString();
    }

}
