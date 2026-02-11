package net.sf.hannah.appnana.positions.validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target(ElementType.FIELD)
@Constraint(validatedBy = UniquePositionNameValidator.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface UniquePositionName {

    String message() default "Nama posisi telah terdaftar pada sistem ini!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
