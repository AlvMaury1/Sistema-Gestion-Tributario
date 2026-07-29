package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.contribuyente.dto.response.MisPeriodoItemResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.MisPeriodosResponse;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MisPeriodosService {

    private static final int DIAS_UMBRAL_PROXIMOS = 15;

    private final PeriodoObligacionRepository periodoObligacionRepository;

    @Transactional(readOnly = true)
    public MisPeriodosResponse obtenerMisPeriodos() {
        Long contribuyenteId = SecurityUtils.getCurrentContribuyenteId();
        if (contribuyenteId == null) {
            throw new AccesoDenegadoException("El usuario autenticado no esta ligado a un contribuyente");
        }
        return obtenerPorContribuyente(contribuyenteId);
    }

    @Transactional(readOnly = true)
    public MisPeriodosResponse obtenerPorContribuyente(Long contribuyenteId) {
        LocalDate hoy = LocalDate.now();
        LocalDate limiteProximas = hoy.plusDays(DIAS_UMBRAL_PROXIMOS);
        List<PeriodoObligacion> periodos = periodoObligacionRepository.findByContribuyenteId(contribuyenteId);

        List<MisPeriodoItemResponse> vencidas = new ArrayList<>();
        List<MisPeriodoItemResponse> proximas = new ArrayList<>();
        List<MisPeriodoItemResponse> alDia = new ArrayList<>();

        for (PeriodoObligacion p : periodos) {
            MisPeriodoItemResponse item = toItem(p, hoy);
            boolean presentado = p.getEstado() != EstadoPeriodo.PENDIENTE && p.getEstado() != EstadoPeriodo.OMISO;
            boolean vencido = p.getFechaVencimiento().isBefore(hoy);
            boolean dentroVentana = !p.getFechaVencimiento().isBefore(hoy) && !p.getFechaVencimiento().isAfter(limiteProximas);

            if (!presentado && vencido) {
                vencidas.add(item);
            } else if (!presentado && dentroVentana) {
                proximas.add(item);
            } else {
                alDia.add(item);
            }
        }
        return new MisPeriodosResponse(vencidas, proximas, alDia);
    }

    private MisPeriodoItemResponse toItem(PeriodoObligacion p, LocalDate hoy) {
        return new MisPeriodoItemResponse(
            p.getId(),
            p.getObligacion().getId(),
            p.getObligacion().getImpuesto().getId(),
            p.getObligacion().getImpuesto().getCodigo(),
            p.getObligacion().getImpuesto().getNombre(),
            p.getObligacion().getImpuesto().getFormulario(),
            p.getAnio(),
            p.getNumeroPeriodo(),
            p.getFechaVencimiento(),
            p.getEstado(),
            ChronoUnit.DAYS.between(hoy, p.getFechaVencimiento())
        );
    }
}
