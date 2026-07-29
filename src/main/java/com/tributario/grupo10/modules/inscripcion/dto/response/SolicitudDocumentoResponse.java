package com.tributario.grupo10.modules.inscripcion.dto.response;

import java.time.LocalDateTime;

public record SolicitudDocumentoResponse(
    Long id,
    String tipo,
    String nombreArchivo,
    LocalDateTime fechaCarga
) {}
