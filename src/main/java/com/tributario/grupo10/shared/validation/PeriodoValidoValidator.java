package com.tributario.grupo10.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

public class PeriodoValidoValidator implements ConstraintValidator<PeriodoValido, Object> {

    private String campoAnio;
    private String campoNumeroPeriodo;

    @Override
    public void initialize(PeriodoValido constraintAnnotation) {
        this.campoAnio = constraintAnnotation.anio();
        this.campoNumeroPeriodo = constraintAnnotation.numeroPeriodo();
    }

    @Override
    public boolean isValid(Object objeto, ConstraintValidatorContext context) {
        if (objeto == null) {
            return true;
        }
        BeanWrapperImpl wrapper = new BeanWrapperImpl(objeto);
        Object valorAnio = wrapper.getPropertyValue(campoAnio);
        Object valorNumero = wrapper.getPropertyValue(campoNumeroPeriodo);

        if (valorAnio == null || valorNumero == null) {
            return true;
        }

        int anio = ((Number) valorAnio).intValue();
        int numero = ((Number) valorNumero).intValue();

        return anio >= 2000 && anio <= 2100 && numero >= 1 && numero <= 12;
    }
}
