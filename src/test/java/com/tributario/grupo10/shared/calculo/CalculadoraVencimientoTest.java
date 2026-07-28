package com.tributario.grupo10.shared.calculo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculadoraVencimientoTest {

    @Test
    @DisplayName("Dia habil sin feriado devuelve la misma fecha")
    void diaHabilDevuelveMismaFecha() {
        LocalDate fecha = LocalDate.of(2026, 2, 16); // lunes
        LocalDate resultado = CalculadoraVencimiento.resolver(fecha, Set.of());
        assertEquals(fecha, resultado);
    }

    @Test
    @DisplayName("Sabado corre a lunes")
    void sabadoCorreALunes() {
        LocalDate sabado = LocalDate.of(2026, 2, 14);
        LocalDate resultado = CalculadoraVencimiento.resolver(sabado, Set.of());
        assertEquals(LocalDate.of(2026, 2, 16), resultado);
    }

    @Test
    @DisplayName("Domingo corre a lunes")
    void domingoCorreALunes() {
        LocalDate domingo = LocalDate.of(2026, 2, 15);
        LocalDate resultado = CalculadoraVencimiento.resolver(domingo, Set.of());
        assertEquals(LocalDate.of(2026, 2, 16), resultado);
    }

    @Test
    @DisplayName("Feriado en lunes corre a martes")
    void feriadoEnLunesCorreAMartes() {
        LocalDate lunes = LocalDate.of(2026, 2, 16);
        LocalDate resultado = CalculadoraVencimiento.resolver(lunes, Set.of(lunes));
        assertEquals(LocalDate.of(2026, 2, 17), resultado);
    }

    @Test
    @DisplayName("Viernes feriado + fin de semana corre al lunes")
    void viernesFeriadoConFinDeSemanaCorreAlLunes() {
        LocalDate viernes = LocalDate.of(2026, 2, 13);
        LocalDate resultado = CalculadoraVencimiento.resolver(viernes, Set.of(viernes));
        assertEquals(LocalDate.of(2026, 2, 16), resultado);
    }

    @Test
    @DisplayName("Lunes feriado seguido de martes feriado corre a miercoles")
    void dosFeriadosConsecutivosCorreAlTercero() {
        LocalDate lunes = LocalDate.of(2026, 2, 16);
        LocalDate martes = LocalDate.of(2026, 2, 17);
        LocalDate resultado = CalculadoraVencimiento.resolver(lunes, Set.of(lunes, martes));
        assertEquals(LocalDate.of(2026, 2, 18), resultado);
    }

    @Test
    @DisplayName("Feriados null no rompe")
    void feriadosNullNoRompe() {
        LocalDate fecha = LocalDate.of(2026, 2, 16);
        LocalDate resultado = CalculadoraVencimiento.resolver(fecha, null);
        assertEquals(fecha, resultado);
    }

    @Test
    @DisplayName("Fecha null lanza IllegalArgumentException")
    void fechaNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
            () -> CalculadoraVencimiento.resolver(null, Set.of()));
    }

    @ParameterizedTest(name = "digito NIT {0}: {1} -> {2}")
    @MethodSource("casosDeLas10TerminacionesDeNit")
    @DisplayName("F-200 IVA: cubre las 10 terminaciones de NIT")
    void resuelveVencimientoParaLas10TerminacionesDeNit(int digitoNit,
                                                       LocalDate fechaCalendario,
                                                       LocalDate esperada) {
        LocalDate resultado = CalculadoraVencimiento.resolver(fechaCalendario, Set.of());
        assertEquals(esperada, resultado, "Fallo terminacion NIT " + digitoNit);
    }

    /**
     * Simula el calendario del F-200 (IVA mensual) para el periodo de febrero 2026,
     * cuyas fechas base en marzo caen segun el ultimo digito del NIT.
     * Verifica el corrimiento a dia habil cuando la fecha base cae en fin de semana.
     */
    static Stream<Arguments> casosDeLas10TerminacionesDeNit() {
        return Stream.of(
            // digito, fechaCalendario (marzo 2026), fecha esperada
            Arguments.of(0, LocalDate.of(2026, 3, 13), LocalDate.of(2026, 3, 13)), // viernes
            Arguments.of(1, LocalDate.of(2026, 3, 14), LocalDate.of(2026, 3, 16)), // sabado -> lunes
            Arguments.of(2, LocalDate.of(2026, 3, 15), LocalDate.of(2026, 3, 16)), // domingo -> lunes
            Arguments.of(3, LocalDate.of(2026, 3, 16), LocalDate.of(2026, 3, 16)), // lunes
            Arguments.of(4, LocalDate.of(2026, 3, 17), LocalDate.of(2026, 3, 17)), // martes
            Arguments.of(5, LocalDate.of(2026, 3, 18), LocalDate.of(2026, 3, 18)), // miercoles
            Arguments.of(6, LocalDate.of(2026, 3, 19), LocalDate.of(2026, 3, 19)), // jueves
            Arguments.of(7, LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 20)), // viernes
            Arguments.of(8, LocalDate.of(2026, 3, 21), LocalDate.of(2026, 3, 23)), // sabado -> lunes
            Arguments.of(9, LocalDate.of(2026, 3, 22), LocalDate.of(2026, 3, 23))  // domingo -> lunes
        );
    }
}
