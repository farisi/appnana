package net.sf.hannah.appnana.welcomes;

import org.springframework.stereotype.Service;

import net.sf.hannah.appnana.employees.EmployeeRepository;

@Service
public class WelcomeConcrete implements WelcomeService {

    private final EmployeeRepository empRepo;

    public WelcomeConcrete(EmployeeRepository empRepo) {
        this.empRepo = empRepo;
    }

    @Override
    public Long totalEmployee() {
        return empRepo.count();
    }

}
