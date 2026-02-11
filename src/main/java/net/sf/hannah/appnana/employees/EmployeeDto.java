package net.sf.hannah.appnana.employees;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import net.sf.hannah.appnana.contracts.ContractDto;
import net.sf.hannah.appnana.departement.DepartmentDto;
import net.sf.hannah.appnana.etc.EmployeeStatus;
import net.sf.hannah.appnana.etc.MaritalStatus;
import net.sf.hannah.appnana.etc.Sex;
import net.sf.hannah.appnana.model.Employee;
import net.sf.hannah.appnana.positions.PositionDto;

public record EmployeeDto(Long id,
        String fullname, String nik, LocalDate dob, int age, String birthplace, Sex sex, MaritalStatus maritalStatus, EmployeeStatus employeeStatus, String email, String phone, String address, LocalDate joinAt, LocalDateTime createdAt, LocalDateTime updatedAt, DepartmentDto department, PositionDto position, List<ContractDto> contracts) {

    public static EmployeeDto fromEntity(Employee employee) {
        List<ContractDto> contracts = new ArrayList<>();
        DepartmentDto department = DepartmentDto.fromEntity(employee.getDepartment());
        PositionDto position = PositionDto.fromEntity(employee.getPosition());

        employee.getContracts().forEach((e) -> contracts.add(new ContractDto(e.getId(), employee.getId(), e.getContractType(), e.getStartDate(), e.getEndDate(), e.getSalary())));

        return new EmployeeDto(
                employee.getId(),
                employee.getFullname(),
                employee.getNik(),
                employee.getDob(),
                LocalDate.now().compareTo(employee.getDob()),
                employee.getBirthplace(),
                employee.getSex(),
                employee.getMaritalStatus(),
                employee.getEmployeeStatus(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getAddress(),
                employee.getJoinAt(),
                employee.getCreatedAt(),
                employee.getUpdatedAt(),
                department,
                position,
                contracts
        );
    }
}
