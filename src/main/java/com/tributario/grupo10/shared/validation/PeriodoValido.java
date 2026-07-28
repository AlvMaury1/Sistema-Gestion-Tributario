package com.tributario.grupo10.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PeriodoValidoValidator.class)
public @interface PeriodoValido {

    String message() default "Periodo invalido: anio fuera de 2000-2100 o numero de periodo fuera de 1-12";

    String anio() default "anio";

    String numeroPeriodo() default "numeroPeriodo";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
