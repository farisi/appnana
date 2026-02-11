package net.sf.hannah.appnana.validators.users;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import net.sf.hannah.appnana.users.UserUpdateRequest;

public class PasswordMatchValidator implements ConstraintValidator<PasswordMatch, UserUpdateRequest> {

    @Override
    public boolean isValid(UserUpdateRequest value, ConstraintValidatorContext context) {
        if (value.password() == null) {
            return true;
        }

        boolean isValid = value.password().equals(value.passwordConfirmation());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Confirm password tidak sama")
                    .addPropertyNode("passwordConfirmation") // arahkan ke field confirmPassword
                    .addConstraintViolation();
        }
        return isValid;
    }

}
