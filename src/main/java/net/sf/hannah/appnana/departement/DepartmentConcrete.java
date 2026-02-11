package net.sf.hannah.appnana.departement;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.model.Department;

@Transactional(readOnly = true)
@Service
public class DepartmentConcrete implements DepartmentService {

    private final static Logger logger = LoggerFactory.getLogger(DepartmentConcrete.class);
    private final DepartmentRepository repo;
    private final EmployeeRepository empRepo;

    public DepartmentConcrete(DepartmentRepository repo, EmployeeRepository empRepo) {
        this.repo = repo;
        this.empRepo = empRepo;
    }

    @Transactional
    @Override
    public DepartmentDto addDepartment(DepartmentDto req) {
        logger.info(" mulai method addDepartment ");
        logger.info(" name " + req.name() + " desc " + req.desc());
        Department department = new Department(req.name(), req.desc());
        Department baru = repo.save(department);
        return new DepartmentDto(baru.getId(), baru.getName(), baru.getDesc());
    }

    @Override
    public DepartmentDto getDepartmentById(Long id) {
        Department department = repo.findById(id).orElseThrow(() -> {
            logger.error(" Tidak ditemukan department dengan id " + id);
            return new RuntimeException(" Tidak ditemukan department dengan id " + id);
        });
        return new DepartmentDto(department.getId(), department.getName(), department.getDesc());
    }

    @Transactional
    @Override
    public void updateDepartment(DepartmentDto req) {

        Department department = repo.findById(req.id()).orElseThrow(() -> {
            logger.error(" Deparment dengan id = " + req.id() + " tidak ditemukan ");
            return new RuntimeException(" Deparment dengan id = " + req.id() + " tidak ditemukan ");
        });

        department.setName(req.name());
        department.setDesc(req.desc());

        repo.save(department);
    }

    @Transactional
    @Override
    public void deleteDepartment(Long id) {
        if (empRepo.existsByDepartmentId(id)) {
            throw new IllegalStateException("Tidak dapat menghapus department karena masih digunakan oleh karyawan");
        }
        repo.deleteById(id);
    }

    @Override
    public List<DepartmentDto> findAll() {
        logger.info("start methode findAll");
        return repo.findAll().stream()
                .map(department -> new DepartmentDto(department.getId(), department.getName(), department.getDesc()))
                .toList();
    }

    @Override
    public Boolean isInUsed(Long id) {
        return empRepo.existsByDepartmentId(id);
    }

}
