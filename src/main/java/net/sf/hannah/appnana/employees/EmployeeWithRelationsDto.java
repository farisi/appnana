package net.sf.hannah.appnana.employees;

import java.time.LocalDate;
import java.time.LocalDateTime;

import net.sf.hannah.appnana.departement.DepartmentDto;
import net.sf.hannah.appnana.etc.EmployeeStatus;
import net.sf.hannah.appnana.etc.MaritalStatus;
import net.sf.hannah.appnana.etc.Sex;
import net.sf.hannah.appnana.positions.PositionDto;
import net.sf.hannah.appnana.users.UserDto;

public record EmployeeWithRelationsDto(Long id, String fullname, String nik, Sex sex, MaritalStatus maritalStatus,
        EmployeeStatus employeeStatus, String email, String phone, String address,
        LocalDate joinAt, LocalDateTime createdAt, LocalDateTime updatedAt, DepartmentDto department, PositionDto position, UserDto user) {

}
