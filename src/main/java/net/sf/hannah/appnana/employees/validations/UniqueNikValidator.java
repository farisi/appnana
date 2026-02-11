
package net.sf.hannah.appnana.employees.validations;

import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import net.sf.hannah.appnana.employees.EmployeeRepository;


@Component
public class UniqueNikValidator implements ConstraintValidator<UniqueNik, String> {

    private final EmployeeRepository repo;

    public UniqueNikValidator(EmployeeRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean isValid(String nik, ConstraintValidatorContext arg1) {
        // TODO Auto-generated method stub
        if(nik==null || nik.isBlank()) {
            return true;
        }
        return !repo.existsByNik(nik);
    }

}
