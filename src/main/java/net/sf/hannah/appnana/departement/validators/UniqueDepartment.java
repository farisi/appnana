package net.sf.hannah.appnana.departement.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueDepartmentValidator.class)
public @interface UniqueDepartment {

    String message() default "Nama departemen sudah terdaftar pada sistem ini!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
