package com.tributario.grupo10.modules.inscripcion.dto.response;

import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.shared.enums.TipoDocumento;
import com.tributario.grupo10.shared.enums.TipoPersona;

import java.time.LocalDateTime;

public record SolicitudSummary(
    Long id,
    String numeroTramite,
    String nitSolicitado,
    TipoPersona tipoPersona,
    TipoDocumento tipoDocumento,
    String numeroDocumento,
    String denominacion,
    String regimenCodigo,
    EstadoSolicitud estado,
    LocalDateTime fechaEnvio,
    LocalDateTime fechaResolucion
) {}
