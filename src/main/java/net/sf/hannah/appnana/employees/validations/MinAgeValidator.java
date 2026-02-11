package net.sf.hannah.appnana.employees.validations;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Component
public class MinAgeValidator implements ConstraintValidator<MinAge, LocalDate> {

    private int minOrEqual;

    @Override
    public void initialize(MinAge constraintAnnotation) {
        this.minOrEqual = constraintAnnotation.minOrEqual();
    }

    @Override
    public boolean isValid(LocalDate t, ConstraintValidatorContext cvc) {
        if (t == null) {
            return true; // biar bisa dikombinasikan dengan @NotNull

        }
        return t.plusYears(minOrEqual).isBefore(LocalDate.now())
                || t.plusYears(minOrEqual).isEqual(LocalDate.now());
    }

}
