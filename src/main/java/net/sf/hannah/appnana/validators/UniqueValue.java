package net.sf.hannah.appnana.validators;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = UniqueValueValidator.class)
@Target({ElementType.TYPE}) // class level, karena kita butuh lebih dari 1 field
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(UniqueValues.class)
public @interface UniqueValue {

    String message() default "Value must be unique";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String field();    // misalnya "email"

    String idField() default "id"; // default id field

    Class<?> entity(); // entity yang akan dicek
}
