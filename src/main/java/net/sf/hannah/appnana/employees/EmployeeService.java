package net.sf.hannah.appnana.employees;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import net.sf.hannah.appnana.etc.PositionLevel;

public interface EmployeeService {

    List<EmployeeDto> all();

    Page<EmployeeDto> getEmployeesPaginated(Pageable pageable);

    Page<EmployeeWithRelationsDto> getEmployeesAndRelationsDtos(Pageable pageable);

    EmployeeRequest findById(Long id);

    EmployeeDto getById(Long id);

    EmployeeWithRelationsDto findByIdWithRelationsDto(Long id);

    EmployeeDto save(EmployeeRequest data);

    void createAccount(Long id);

    boolean existsByEmail(String email);

    List<EmployeeDto> findByPositionPositionLevel(PositionLevel p);

}
