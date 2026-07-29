package com.tributario.grupo10.modules.declaracion.util;

import com.tributario.grupo10.modules.administracion.service.FeriadoService;
import com.tributario.grupo10.shared.calculo.CalculadoraVencimiento;
import com.tributario.grupo10.shared.enums.CierreGestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Month;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CalculadoraVencimientoIue {

    private static final int DIAS_POSTERIORES_CIERRE = 120;

    private final FeriadoService feriadoService;

    public LocalDate resolver(CierreGestion cierre, int anioCierre) {
        Month mesCierre = mesDeCierre(cierre);
        LocalDate finGestion = LocalDate.of(anioCierre, mesCierre, 1).withDayOfMonth(mesCierre.length(esBisiesto(anioCierre)));
        LocalDate fechaBase = finGestion.plusDays(DIAS_POSTERIORES_CIERRE);
        Set<LocalDate> feriados = feriadoService.obtenerFechasEnRango(fechaBase.minusDays(30), fechaBase.plusDays(30));
        return CalculadoraVencimiento.resolver(fechaBase, feriados);
    }

    private Month mesDeCierre(CierreGestion c) {
        return switch (c) {
            case MARZO -> Month.MARCH;
            case JUNIO -> Month.JUNE;
            case SEPTIEMBRE -> Month.SEPTEMBER;
            case DICIEMBRE -> Month.DECEMBER;
        };
    }

    private boolean esBisiesto(int anio) {
        return java.time.Year.isLeap(anio);
    }
}
