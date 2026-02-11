package net.sf.hannah.appnana.positions.validator;

import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import net.sf.hannah.appnana.positions.PositionService;

@Component
public class UniquePositionNameValidator implements ConstraintValidator<UniquePositionName, String> {

    private final PositionService service;

    public UniquePositionNameValidator(PositionService service) {
        this.service = service;
    }

    @Override
    public boolean isValid(String t, ConstraintValidatorContext cvc) {
        if (t == null || t.isBlank()) {
            return true;
        }
        return !service.isPositionExist(t);
    }

}
