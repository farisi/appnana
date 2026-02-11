package net.sf.hannah.appnana.employees;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    public Boolean existsByNik(String nik);

    public boolean existsByDepartmentId(Long id);

    public boolean existsByPositionId(Long id);

    public boolean existsByEmail(String email);

    public List<Employee> findByPositionId(Long id);

    public Optional<Employee> findByUserId(Long id);

    @Query("""
            select d.headDeparment.id 
            from Employee e
            join e.department d 
            where e.id = :employeeId
            """)
    Long findDepartmentHeadIdByEmployeeId(Long employeeId);

    List<Employee> findByPositionPositionLevel(PositionLevel p);

}
