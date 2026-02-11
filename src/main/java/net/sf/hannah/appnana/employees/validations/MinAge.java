package net.sf.hannah.appnana.employees.validations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target(ElementType.FIELD)
@Constraint(validatedBy = MinAgeValidator.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface MinAge {

    String message() default "Umur yang dimasukan harus lebih kecil!";

    int minOrEqual();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
