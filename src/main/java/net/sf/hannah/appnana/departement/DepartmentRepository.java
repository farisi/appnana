package net.sf.hannah.appnana.departement;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    public Boolean existsByName(String name);
}
