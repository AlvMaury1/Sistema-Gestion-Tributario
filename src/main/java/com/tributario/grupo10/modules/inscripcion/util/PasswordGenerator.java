package com.tributario.grupo10.modules.inscripcion.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Genera contrasenias temporales para contribuyentes recien aprobados.
 * Longitud 10 (dentro del rango pedido 8-12) y garantiza al menos:
 *  - 1 letra minuscula
 *  - 1 letra mayuscula
 *  - 1 digito
 *  - 1 simbolo
 * El orden se aleatoriza para evitar contrasenias predecibles.
 */
@Component
public class PasswordGenerator {

    private static final String MINUSCULAS = "abcdefghijkmnpqrstuvwxyz";  // sin l ni o
    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";  // sin I ni O
    private static final String DIGITOS    = "23456789";                   // sin 0 ni 1
    private static final String SIMBOLOS   = "!@#$%&*";

    private static final int LONGITUD = 10;

    private final SecureRandom random = new SecureRandom();

    public String generar() {
        List<Character> caracteres = new ArrayList<>(LONGITUD);
        caracteres.add(random(MINUSCULAS));
        caracteres.add(random(MAYUSCULAS));
        caracteres.add(random(DIGITOS));
        caracteres.add(random(SIMBOLOS));

        String todos = MINUSCULAS + MAYUSCULAS + DIGITOS + SIMBOLOS;
        while (caracteres.size() < LONGITUD) {
            caracteres.add(random(todos));
        }

        Collections.shuffle(caracteres, random);

        StringBuilder sb = new StringBuilder(LONGITUD);
        caracteres.forEach(sb::append);
        return sb.toString();
    }

    private char random(String pool) {
        return pool.charAt(random.nextInt(pool.length()));
    }
}
