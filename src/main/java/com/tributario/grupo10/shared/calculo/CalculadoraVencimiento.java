package com.tributario.grupo10.shared.calculo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/**
 * Motor de resolucion de fecha de vencimiento. Sin dependencias de Spring/JPA.
 *
 * Regla: partiendo de la fecha del calendario (impuesto + anio + numero_periodo + digito_nit),
 * si cae en sabado, domingo o feriado, se corre al siguiente dia habil.
 */
public final class CalculadoraVencimiento {

    private CalculadoraVencimiento() {
        throw new AssertionError("Clase utilitaria: no debe instanciarse");
    }

    public static LocalDate resolver(LocalDate fechaCalendario, Set<LocalDate> feriados) {
        if (fechaCalendario == null) {
            throw new IllegalArgumentException("fechaCalendario es obligatoria");
        }
        Set<LocalDate> feriadosSeguros = feriados == null ? Set.of() : feriados;

        LocalDate fecha = fechaCalendario;
        while (esDiaNoHabil(fecha, feriadosSeguros)) {
            fecha = fecha.plusDays(1);
        }
        return fecha;
    }

    private static boolean esDiaNoHabil(LocalDate fecha, Set<LocalDate> feriados) {
        DayOfWeek dow = fecha.getDayOfWeek();
        return dow == DayOfWeek.SATURDAY
            || dow == DayOfWeek.SUNDAY
            || feriados.contains(fecha);
    }
}
