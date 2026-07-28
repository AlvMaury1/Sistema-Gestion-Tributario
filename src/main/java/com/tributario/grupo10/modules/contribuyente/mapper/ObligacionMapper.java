package com.tributario.grupo10.modules.contribuyente.mapper;

import com.tributario.grupo10.modules.contribuyente.dto.response.ObligacionResumenResponse;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ObligacionMapper {

    public ObligacionResumenResponse toResumen(Obligacion obligacion, LocalDate proximoVencimiento) {
        return new ObligacionResumenResponse(
            obligacion.getId(),
            obligacion.getImpuesto().getCodigo(),
            obligacion.getImpuesto().getNombre(),
            obligacion.getImpuesto().getPeriodicidad().name(),
            obligacion.getFechaInicio(),
            obligacion.getFechaFin(),
            proximoVencimiento
        );
    }
}
