package com.tributario.grupo10.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NitValidoValidator.class)
public @interface NitValido {

    String message() default "NIT invalido: debe contener entre 5 y 15 digitos numericos";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
