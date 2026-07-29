package com.tributario.grupo10.shared.calculo;

import com.tributario.grupo10.shared.enums.CierreGestion;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.Optional;
import java.util.Set;

public final class CalculadoraVencimiento {

    private static final int DIA_BASE_IVA_IT = 13;
    private static final int DIAS_POSTERIORES_CIERRE_IUE = 120;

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

    public static LocalDate resolverMensual(Optional<LocalDate> override,
                                            int anio,
                                            int numeroPeriodo,
                                            int digitoNit,
                                            Set<LocalDate> feriados) {
        LocalDate base = override.orElseGet(() -> fechaBaseMensual(anio, numeroPeriodo, digitoNit));
        return resolver(base, feriados);
    }

    public static LocalDate resolverAnual(Optional<LocalDate> override,
                                          CierreGestion cierreGestion,
                                          int anioCierre,
                                          Set<LocalDate> feriados) {
        LocalDate base = override.orElseGet(() -> fechaBaseAnual(cierreGestion, anioCierre));
        return resolver(base, feriados);
    }

    public static LocalDate fechaBaseMensual(int anio, int numeroPeriodo, int digitoNit) {
        if (numeroPeriodo < 1 || numeroPeriodo > 12) {
            throw new IllegalArgumentException("numeroPeriodo debe estar entre 1 y 12");
        }
        if (digitoNit < 0 || digitoNit > 9) {
            throw new IllegalArgumentException("digitoNit debe estar entre 0 y 9");
        }
        YearMonth periodo = YearMonth.of(anio, numeroPeriodo).plusMonths(1);
        int dia = DIA_BASE_IVA_IT + digitoNit;
        return periodo.atDay(Math.min(dia, periodo.lengthOfMonth()));
    }

    public static LocalDate fechaBaseAnual(CierreGestion cierreGestion, int anioCierre) {
        if (cierreGestion == null) {
            throw new IllegalArgumentException("cierreGestion es obligatoria para calcular vencimiento anual");
        }
        Month mesCierre = mesDeCierre(cierreGestion);
        LocalDate finGestion = YearMonth.of(anioCierre, mesCierre).atEndOfMonth();
        return finGestion.plusDays(DIAS_POSTERIORES_CIERRE_IUE);
    }

    private static Month mesDeCierre(CierreGestion c) {
        return switch (c) {
            case MARZO -> Month.MARCH;
            case JUNIO -> Month.JUNE;
            case SEPTIEMBRE -> Month.SEPTEMBER;
            case DICIEMBRE -> Month.DECEMBER;
        };
    }

    private static boolean esDiaNoHabil(LocalDate fecha, Set<LocalDate> feriados) {
        DayOfWeek dow = fecha.getDayOfWeek();
        return dow == DayOfWeek.SATURDAY
            || dow == DayOfWeek.SUNDAY
            || feriados.contains(fecha);
    }
}
