package com.tributario.grupo10.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class NitValidoValidator implements ConstraintValidator<NitValido, String> {

    private static final Pattern PATRON = Pattern.compile("^[0-9]{5,15}$");

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        if (valor == null) {
            return true;
        }
        return PATRON.matcher(valor).matches();
    }
}
