package net.sf.hannah.appnana.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import net.sf.hannah.appnana.auth.ResetPassword;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, ResetPassword> {

    @Override
    public boolean isValid(ResetPassword request, ConstraintValidatorContext context) {
        if (request.newPassword() == null || request.confirmPassword() == null) {
            return false;
        }
        boolean isValid = request.newPassword().equals(request.confirmPassword());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Confirm password tidak sama")
                    .addPropertyNode("confirmPassword") // arahkan ke field confirmPassword
                    .addConstraintViolation();
        }
        return isValid;
    }
}
