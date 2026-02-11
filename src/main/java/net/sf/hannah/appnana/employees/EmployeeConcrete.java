package net.sf.hannah.appnana.employees;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.contracts.ContractDto;
import net.sf.hannah.appnana.departement.DepartmentDto;
import net.sf.hannah.appnana.departement.DepartmentRepository;
import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.groups.GroupRepository;
import net.sf.hannah.appnana.model.Department;
import net.sf.hannah.appnana.model.Employee;
import net.sf.hannah.appnana.model.Group;
import net.sf.hannah.appnana.model.Position;
import net.sf.hannah.appnana.model.User;
import net.sf.hannah.appnana.positions.PositionDto;
import net.sf.hannah.appnana.positions.PositionRepository;
import net.sf.hannah.appnana.users.UserDto;
import net.sf.hannah.appnana.users.UserRequest;
import net.sf.hannah.appnana.users.UserService;

@Transactional(readOnly = true)
@Service
public class EmployeeConcrete implements EmployeeService {

    private final static Logger logger = LoggerFactory.getLogger(EmployeeConcrete.class);
    private final EmployeeRepository repo;
    private final DepartmentRepository divRepo;
    private final PositionRepository posRepo;
    private final UserService userSrv;
    private final GroupRepository groupRepo;

    public EmployeeConcrete(EmployeeRepository repo, DepartmentRepository divRepo,
            PositionRepository posRepo, UserService userSrv, GroupRepository groupRepo) {
        this.repo = repo;
        this.divRepo = divRepo;
        this.posRepo = posRepo;
        this.userSrv = userSrv;
        this.groupRepo = groupRepo;

    }

    @Override
    public List<EmployeeDto> all() {
        return repo.findAll()
                .stream()
                .map(employee -> {
                    DepartmentDto.fromEntity(employee.getDepartment());
                    PositionDto.fromEntity(employee.getPosition());
                    return EmployeeDto.fromEntity(employee);
                })
                .toList();
    }

    @Override
    public Page<EmployeeDto> getEmployeesPaginated(Pageable pageable) {
        return repo.findAll(pageable)
                .map(employee -> {

                    DepartmentDto.fromEntity(employee.getDepartment());
                    PositionDto.fromEntity(employee.getPosition());
                    return EmployeeDto.fromEntity(employee);
                });
    }

    @Override
    public EmployeeRequest findById(Long id) {
        Employee e = repo.findById(id).orElseThrow(() -> {
            logger.error("data pegawai dengan id= " + id + " tidak bisa ditemukan!");
            return new RuntimeException(" data pegawai dengan id= " + id + " tidak bisa ditemukan!");
        });

        EmployeeRequest er = new EmployeeRequest();
        er.setId(e.getId());
        er.setFullname(e.getFullname());
        er.setNik(e.getNik());
        er.setEmail(e.getEmail());
        er.setSex(e.getSex());
        er.setPhone(e.getPhone());
        er.setMaritalStatus(e.getMaritalStatus());
        er.setEmployeeStatus(e.getEmployeeStatus());
        er.setAddress(e.getAddress());
        er.setBirthplace(e.getBirthplace());
        er.setDob(e.getDob());
        er.setJoinAt(e.getJoinAt());
        er.setDepartment(e.getDepartment().getId());
        er.setPosition(e.getPosition().getId());
        return er;
    }

    @Transactional
    @Override
    public EmployeeDto save(EmployeeRequest req) {
        Employee emp;
        if (req.getId() == null) {
            emp = new Employee();
        } else {
            emp = repo.findById(req.getId()).orElseThrow(() -> new RuntimeException("Data tidak ditemukan!"));
        }

        emp.setFullname(req.getFullname()
        );

        emp.setEmail(req.getEmail()
        );

        emp.setNik(req.getNik());
        emp.setAddress(req.getAddress());
        emp.setBirthplace(req.getBirthplace());
        emp.setDob(req.getDob());
        emp.setPhone(req.getPhone());
        emp.setSex(req.getSex());
        emp.setMaritalStatus(req.getMaritalStatus());
        emp.setEmployeeStatus(req.getEmployeeStatus());
        emp.setJoinAt(req.getJoinAt());
        Department d = divRepo.getReferenceById(req.getDepartment());
        emp.setDepartment(d);
        Position p = posRepo.getReferenceById(req.getPosition());
        emp.setPosition(p);

        if (req.getIsCreateUser()) {
            Group group = groupRepo.findByName("officer").orElseGet(null);
            // groupDto = new GroupDto(group.getId(), group.getName(), group.getDisplayName(), group.getDesc());
            User user = userSrv.save(new UserRequest(null, emp.getFullname(), emp.getEmail(), "employee123", group.getId(), new HashSet<>(), LocalDate.now().plusYears(1)));
            emp.setUser(user);
        }
        repo.save(emp);

        List<ContractDto> contracts = new ArrayList<>();
        emp.getContracts().stream().map(e -> contracts.add(new ContractDto(e.getId(), e.getId(), e.getContractType(), e.getStartDate(), e.getEndDate(), e.getSalary())));

        return EmployeeDto.fromEntity(emp);
    }

    @Override
    public Page<EmployeeWithRelationsDto> getEmployeesAndRelationsDtos(Pageable pageable) {
        return repo.findAll(pageable)
                .map(employee -> new EmployeeWithRelationsDto(
                employee.getId(),
                employee.getFullname(),
                employee.getNik(),
                employee.getSex(),
                employee.getMaritalStatus(),
                employee.getEmployeeStatus(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getAddress(),
                employee.getJoinAt(),
                employee.getCreatedAt(),
                employee.getUpdatedAt(),
                new DepartmentDto(employee.getDepartment().getId(), employee.getDepartment().getName(), employee.getDepartment().getDesc()),
                PositionDto.fromEntity(employee.getPosition()),
                Optional.ofNullable(employee.getUser()).map(u -> new UserDto(u.getId(), u.getName(), u.getEmail(), u.getGroup().getDisplayName(), u.getExpiredAt())).orElse(null)
        )
                );
    }

    @Override
    public EmployeeWithRelationsDto findByIdWithRelationsDto(Long id) {
        Employee employee = repo.findById(id).orElseThrow(() -> {
            logger.error("data pegawai dengan id= " + id + " tidak bisa ditemukan!");
            return new RuntimeException(" data pegawai dengan id= " + id + " tidak bisa ditemukan!");
        });
        return new EmployeeWithRelationsDto(
                employee.getId(),
                employee.getFullname(),
                employee.getNik(),
                employee.getSex(),
                employee.getMaritalStatus(),
                employee.getEmployeeStatus(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getAddress(),
                employee.getJoinAt(),
                employee.getCreatedAt(),
                employee.getUpdatedAt(),
                new DepartmentDto(employee.getDepartment().getId(), employee.getDepartment().getName(), employee.getDepartment().getDesc()),
                PositionDto.fromEntity(employee.getPosition()),
                Optional.ofNullable(employee.getUser()).map(u -> new UserDto(u.getId(), u.getName(), u.getEmail(), u.getGroup().getDisplayName(), u.getExpiredAt())).orElse(null)
        );
    }

    @Transactional
    @Override
    public void createAccount(Long id) {
        Employee emp = repo.findById(id).orElseThrow(() -> {
            logger.error("data pegawai dengan id= " + id + " tidak bisa ditemukan!");
            return new RuntimeException(" data pegawai dengan id= " + id + " tidak bisa ditemukan!");
        });
        User u = userSrv.save(new UserRequest(null, emp.getFullname(), emp.getEmail(), "employee123", null, new HashSet<>(), null));
        emp.setUser(u);
    }

    @Override
    public EmployeeDto getById(Long id) {

        Employee emp = repo.findById(id).orElseThrow(() -> new RuntimeException(" data pegawai dengan id= " + id + " tidak bisa ditemukan!"));
        return EmployeeDto.fromEntity(emp);
    }

    @Override
    public boolean existsByEmail(String email) {
        // TODO Auto-generated method stub
        return repo.existsByEmail(email);
    }

    @Override
    public List<EmployeeDto> findByPositionPositionLevel(PositionLevel p) {
        return repo.findByPositionPositionLevel(p)
                .stream()
                .map((pt) -> EmployeeDto.fromEntity(pt))
                .toList();
    }

}
