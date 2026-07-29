package com.tributario.grupo10.modules.fiscalizacion.mapper;

import com.tributario.grupo10.modules.fiscalizacion.dto.response.AlertaResponse;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.HallazgoResponse;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.OrdenResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.AlertaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.Hallazgo;
import com.tributario.grupo10.modules.fiscalizacion.entity.OrdenVerificacion;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FiscalizacionMapper {

    public AlertaResponse toAlertaResponse(AlertaInconsistencia a) {
        return new AlertaResponse(
            a.getId(),
            a.getRegla(),
            a.getContribuyente().getId(),
            a.getContribuyente().getNit(),
            a.getContribuyente().getDenominacion(),
            a.getImpuesto().getId(),
            a.getImpuesto().getCodigo(),
            a.getAnio(),
            a.getNumeroPeriodo(),
            a.getSeveridad(),
            a.getDiferencia(),
            a.getDetalle(),
            a.getEstado(),
            a.getFechaDeteccion(),
            a.getNotas()
        );
    }

    public HallazgoResponse toHallazgoResponse(Hallazgo h) {
        return new HallazgoResponse(
            h.getId(),
            h.getOrden().getId(),
            h.getTipoHallazgo(),
            h.getDescripcion(),
            h.getMontoSugerido(),
            h.getReferenciaDeclaracionId(),
            h.getReferenciaFacturaId()
        );
    }

    public OrdenResponse toOrdenResponse(OrdenVerificacion o, List<Hallazgo> hallazgos) {
        List<HallazgoResponse> lista = hallazgos == null ? List.of() : hallazgos.stream().map(this::toHallazgoResponse).toList();
        return new OrdenResponse(
            o.getId(),
            o.getNumero(),
            o.getFiscalizador().getId(),
            o.getFiscalizador().getUsername(),
            o.getContribuyente().getId(),
            o.getContribuyente().getNit(),
            o.getContribuyente().getDenominacion(),
            o.getAlcanceImpuesto().getId(),
            o.getAlcanceImpuesto().getCodigo(),
            o.getAlcanceAnio(),
            o.getAlcancePeriodoDesde(),
            o.getAlcancePeriodoHasta(),
            o.getEstado(),
            o.getFechaEmision(),
            o.getFechaCierre(),
            o.getConclusion(),
            o.getMontoDeterminado(),
            o.getAlertaOrigen() == null ? null : o.getAlertaOrigen().getId(),
            lista
        );
    }
}
