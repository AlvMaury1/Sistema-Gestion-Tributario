package com.tributario.grupo10.modules.inscripcion.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordGeneratorTest {

    private final PasswordGenerator generator = new PasswordGenerator();

    @Test
    void generaPasswordConLongitudEsperada() {
        for (int i = 0; i < 20; i++) {
            String pwd = generator.generar();
            assertThat(pwd).as("largo esperado").hasSize(10);
            assertThat(pwd)
                .as("iteracion %d - password %s", i, pwd)
                .matches(".*[a-z].*")   // al menos 1 minuscula
                .matches(".*[A-Z].*")   // al menos 1 mayuscula
                .matches(".*[0-9].*")   // al menos 1 digito
                .matches(".*[!@#$%&*].*"); // al menos 1 simbolo
        }
    }

    @Test
    void dosPasswordsConsecutivosNoSonIguales() {
        String a = generator.generar();
        String b = generator.generar();
        assertThat(a).isNotEqualTo(b);
    }
}
