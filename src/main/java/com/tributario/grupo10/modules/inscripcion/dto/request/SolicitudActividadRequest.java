package com.tributario.grupo10.modules.inscripcion.dto.request;

import jakarta.validation.constraints.NotNull;

public record SolicitudActividadRequest(
    @NotNull
    Long actividadEconomicaId,

    boolean esPrincipal
) {}
