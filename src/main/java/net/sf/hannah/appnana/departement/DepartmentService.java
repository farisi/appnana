package net.sf.hannah.appnana.departement;

import java.util.List;

public interface DepartmentService {

    // Define service methods here, for example:
    List<DepartmentDto> findAll();

    DepartmentDto addDepartment(DepartmentDto department);

    DepartmentDto getDepartmentById(Long id);

    void updateDepartment(DepartmentDto department);

    void deleteDepartment(Long id);

    public Boolean isInUsed(Long id);
}
