package net.sf.hannah.appnana.contracts;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.model.Contract;
import net.sf.hannah.appnana.model.Employee;

@Transactional(readOnly = true)
@Service
public class ContractConcrete implements ContractService {

    private final ContractRepository repo;
    private final EmployeeRepository empRepo;

    public ContractConcrete(ContractRepository repo, EmployeeRepository empRepo) {
        this.repo = repo;
        this.empRepo = empRepo;
    }

    @Transactional
    @Override
    public ContractDto save(ContractRequest req) {
        Contract c;
        if (req.id() == null) {
            System.out.println("object baru");
            c = new Contract();
        } else {
            System.out.println("Object lama");
            c = repo.findById(req.id()).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        }
        Employee e = empRepo.getReferenceById(req.employeeId());
        c.setEmployee(e);
        c.setContractType(req.ct());
        c.setStartDate(req.startDate());
        c.setEndDate(req.endDate());
        c.setSalary(req.salary());

        Contract newContract = repo.save(c);

        return new ContractDto(newContract.getId(), newContract.getEmployee().getId(), newContract.getContractType(), newContract.getStartDate(), newContract.getEndDate(), newContract.getSalary());
    }

    @Override
    public ContractRequest findById(Long id) {
        Contract newContract = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        return new ContractRequest(newContract.getId(), newContract.getEmployee().getId(), newContract.getContractType(), newContract.getStartDate(), newContract.getEndDate(), newContract.getSalary());
    }

    @Override
    public Page<ContractDto> all(Pageable page) {
        return repo.findAll(page).map(newContract -> new ContractDto(newContract.getId(), newContract.getEmployee().getId(), newContract.getContractType(), newContract.getStartDate(), newContract.getEndDate(), newContract.getSalary()));
    }

    @Override
    public void destroy(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<ContractDto> contractEmployeeId(Long empoloyeeId) {
        return repo.findByEmployeeId(empoloyeeId).stream()
                .map(newContract -> new ContractDto(newContract.getId(), newContract.getEmployee().getId(), newContract.getContractType(), newContract.getStartDate(), newContract.getEndDate(), newContract.getSalary()))
                .toList();
    }

    @Override
    public ContractDto getById(Long id) {
        Contract newContract = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        return new ContractDto(newContract.getId(), newContract.getEmployee().getId(), newContract.getContractType(), newContract.getStartDate(), newContract.getEndDate(), newContract.getSalary());
    }

}
