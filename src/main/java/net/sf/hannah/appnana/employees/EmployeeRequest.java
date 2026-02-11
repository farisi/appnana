package net.sf.hannah.appnana.employees;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import net.sf.hannah.appnana.employees.validations.MinAge;
import net.sf.hannah.appnana.etc.EmployeeStatus;
import net.sf.hannah.appnana.etc.MaritalStatus;
import net.sf.hannah.appnana.etc.Sex;
import net.sf.hannah.appnana.model.Employee;
import net.sf.hannah.appnana.users.UserDto;
import net.sf.hannah.appnana.validators.UniqueValue;

@UniqueValue(entity = Employee.class, field = "nik", message = "Nik yang kamu masukan sudah ada pada sistem ini!")
@UniqueValue(entity = Employee.class, field = "email", message = "Email yang kamu masukan sudah ada pada sistem ini!")
public class EmployeeRequest {

    private Long id;

    @NotBlank(message = "Nama lengkap tidak boleh kosong!")
    private String fullname;

    @NotBlank(message = "NIK tidak boleh kosong!")
    private String nik;

    private Sex sex = Sex.MALE;

    @NotBlank(message = "Tempat lahir tidak boleh dikosongkan!")
    private String birthplace;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Tanggal lahir tidak boleh dikosongkan!")
    @MinAge(minOrEqual = 17, message = "Umur minimal 17 Tahun!")
    private LocalDate dob;

    @NotNull(message = "Silahkan pilih salah satu status penikahan!")
    private MaritalStatus maritalStatus;

    @NotNull(message = "Silahkan pilih salah satu status pegawai!")
    private EmployeeStatus employeeStatus;

    @NotBlank(message = "Email tidak boleh kosong!")
    private String email;

    @NotBlank(message = "Nomor telpon tidak boleh kosong!")
    private String phone;

    private String address;

    @PastOrPresent(message = "Tanggal tidak boleh di masa depan")
    @NotNull(message = "Tanggal bergabung tidak boleh kosong!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate joinAt;

    @NotNull(message = " Harus memilih salah satu!")
    private Long department;

    private UserDto user;

    @NotNull(message = "Harus memilih salah satu!")
    private Long position;

    private Boolean isCreateUser = false;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public void setBirthplace(String birthplace) {
        this.birthplace = birthplace;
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

    public LocalDate getJoinAt() {
        return joinAt;
    }

    public void setJoinAt(LocalDate joinAt) {
        this.joinAt = joinAt;
    }

    public Long getDepartment() {
        return department;
    }

    public void setDepartment(Long department) {
        this.department = department;
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
        this.user = user;
    }

    public Long getPosition() {
        return position;
    }

    public void setPosition(Long position) {
        this.position = position;
    }

    public Boolean getIsCreateUser() {
        return isCreateUser;
    }

    public void setIsCreateUser(Boolean isCreateUser) {
        this.isCreateUser = isCreateUser;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("EmployeeRequest{");
        sb.append("id=").append(id);
        sb.append(", fullname=").append(fullname);
        sb.append(", nik=").append(nik);
        sb.append(", sex=").append(sex);
        sb.append(", birthplace=").append(birthplace);
        sb.append(", dob=").append(dob);
        sb.append(", maritalStatus=").append(maritalStatus);
        sb.append(", employeeStatus=").append(employeeStatus);
        sb.append(", email=").append(email);
        sb.append(", phone=").append(phone);
        sb.append(", address=").append(address);
        sb.append(", joinAt=").append(joinAt);
        sb.append(", deparment=").append(department);
        sb.append(", user=").append(user);
        sb.append(", position=").append(position);
        sb.append('}');
        return sb.toString();
    }

}
