package com.tributario.grupo10.modules.inscripcion.dto.response;

public record SolicitudActividadResponse(
    Long id,
    Long actividadEconomicaId,
    String actividadCodigo,
    String actividadDescripcion,
    boolean esPrincipal
) {}
