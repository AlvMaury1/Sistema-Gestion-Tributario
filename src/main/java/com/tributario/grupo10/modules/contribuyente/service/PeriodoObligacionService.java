package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;
import com.tributario.grupo10.modules.administracion.service.CalendarioVencimientoService;
import com.tributario.grupo10.modules.administracion.service.FeriadoService;
import com.tributario.grupo10.modules.contribuyente.dto.response.PeriodoObligacionResponse;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.shared.calculo.CalculadoraVencimiento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PeriodoObligacionService {

    private final PeriodoObligacionRepository periodoRepository;
    private final CalendarioVencimientoService calendarioService;
    private final FeriadoService feriadoService;

    @Transactional
    public List<PeriodoObligacionResponse> generarPeriodosExigibles(Obligacion obligacion) {
        LocalDate inicio = obligacion.getFechaInicio();
        LocalDate corte = obligacion.getFechaFin() != null ? obligacion.getFechaFin() : LocalDate.now();
        Short digitoNit = extraerUltimoDigitoNit(obligacion.getContribuyente().getNit());

        Set<LocalDate> feriados = feriadoService.obtenerFechasEnRango(
            inicio.minusDays(30),
            corte.plusDays(60)
        );

        List<PeriodoObligacion> creados = new ArrayList<>();

        if (obligacion.getImpuesto().getPeriodicidad() == PeriodicidadImpuesto.MENSUAL) {
            creados = generarMensual(obligacion, inicio, corte, digitoNit, feriados);
        } else {
            creados = generarAnual(obligacion, inicio, corte, digitoNit, feriados);
        }

        return creados.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PeriodoObligacionResponse> listarPorObligacion(Long obligacionId) {
        return periodoRepository.findByObligacionIdOrderByAnioDescNumeroPeriodoDesc(obligacionId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private List<PeriodoObligacion> generarMensual(Obligacion obligacion,
                                                   LocalDate inicio,
                                                   LocalDate corte,
                                                   Short digitoNit,
                                                   Set<LocalDate> feriados) {
        List<PeriodoObligacion> creados = new ArrayList<>();
        YearMonth primerPeriodo = YearMonth.from(inicio);
        YearMonth ultimoPeriodoCerrado = YearMonth.from(corte).minusMonths(1);

        YearMonth cursor = primerPeriodo;
        while (!cursor.isAfter(ultimoPeriodoCerrado)) {
            short anio = (short) cursor.getYear();
            short numeroPeriodo = (short) cursor.getMonthValue();

            if (periodoRepository.findByObligacionIdAndAnioAndNumeroPeriodo(obligacion.getId(), anio, numeroPeriodo).isEmpty()) {
                Optional<LocalDate> override = calendarioService.resolverFechaCalendario(
                    obligacion.getImpuesto().getId(), anio, numeroPeriodo, digitoNit
                );
                LocalDate vencimiento = CalculadoraVencimiento.resolverMensual(
                    override, anio, numeroPeriodo, digitoNit, feriados
                );

                PeriodoObligacion periodo = new PeriodoObligacion();
                periodo.setObligacion(obligacion);
                periodo.setAnio(anio);
                periodo.setNumeroPeriodo(numeroPeriodo);
                periodo.setFechaVencimiento(vencimiento);
                periodo.setEstado(EstadoPeriodo.PENDIENTE);
                creados.add(periodoRepository.save(periodo));
            }
            cursor = cursor.plusMonths(1);
        }
        return creados;
    }

    private List<PeriodoObligacion> generarAnual(Obligacion obligacion,
                                                 LocalDate inicio,
                                                 LocalDate corte,
                                                 Short digitoNit,
                                                 Set<LocalDate> feriados) {
        List<PeriodoObligacion> creados = new ArrayList<>();
        int primerAnio = inicio.getYear();
        int ultimoAnioCerrado = corte.getYear() - 1;

        for (int anio = primerAnio; anio <= ultimoAnioCerrado; anio++) {
            short a = (short) anio;
            short numeroPeriodo = 1;
            if (periodoRepository.findByObligacionIdAndAnioAndNumeroPeriodo(obligacion.getId(), a, numeroPeriodo).isEmpty()) {
                Optional<LocalDate> override = calendarioService.resolverFechaCalendario(
                    obligacion.getImpuesto().getId(), a, numeroPeriodo, digitoNit
                );
                LocalDate vencimiento = CalculadoraVencimiento.resolverAnual(
                    override,
                    obligacion.getContribuyente().getCierreGestion(),
                    anio,
                    feriados
                );

                PeriodoObligacion periodo = new PeriodoObligacion();
                periodo.setObligacion(obligacion);
                periodo.setAnio(a);
                periodo.setNumeroPeriodo(numeroPeriodo);
                periodo.setFechaVencimiento(vencimiento);
                periodo.setEstado(EstadoPeriodo.PENDIENTE);
                creados.add(periodoRepository.save(periodo));
            }
        }
        return creados;
    }

    private Short extraerUltimoDigitoNit(String nit) {
        char ultimo = nit.charAt(nit.length() - 1);
        return (short) Character.digit(ultimo, 10);
    }

    private PeriodoObligacionResponse toResponse(PeriodoObligacion p) {
        return new PeriodoObligacionResponse(
            p.getId(),
            p.getObligacion().getId(),
            p.getAnio(),
            p.getNumeroPeriodo(),
            p.getFechaVencimiento(),
            p.getEstado()
        );
    }
}
