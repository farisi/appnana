package net.sf.hannah.appnana.departement.validators;

import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import net.sf.hannah.appnana.departement.DepartmentRepository;

@Component
public class UniqueDepartmentValidator implements ConstraintValidator<UniqueDepartment, String> {

    private final DepartmentRepository repo;

    public UniqueDepartmentValidator(DepartmentRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean isValid(String t, ConstraintValidatorContext cvc) {
        if (t == null || t.isBlank()) {
            return true;
        }
        return !repo.existsByName(t);
    }

}
