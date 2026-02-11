package net.sf.hannah.appnana.approval.department;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.DepartmentApprover;

public interface DepartmentApproverRepository extends JpaRepository<DepartmentApprover, Long> {

    List<DepartmentApprover> findByDepartmentIdAndIsActiveTrueOrderByLevelAsc(Long departmentId);
}
