package com.tributario.grupo10.modules.fiscalizacion.util;

import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoOrdenVerificacion;
import com.tributario.grupo10.modules.fiscalizacion.repository.OrdenVerificacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AlcanceFiscalizacionUtil {

    private static final List<EstadoOrdenVerificacion> ESTADOS_ACTIVOS = List.of(
        EstadoOrdenVerificacion.EMITIDA,
        EstadoOrdenVerificacion.EN_REVISION
    );

    private final OrdenVerificacionRepository ordenRepository;

    public boolean puedeVer(Long fiscalizadorId, Long contribuyenteId, Long impuestoId, Short anio, Short periodo) {
        if (fiscalizadorId == null || contribuyenteId == null || impuestoId == null || anio == null || periodo == null) {
            return false;
        }
        return !ordenRepository.buscarAlcance(fiscalizadorId, contribuyenteId, impuestoId, anio, periodo, ESTADOS_ACTIVOS)
            .isEmpty();
    }
}
