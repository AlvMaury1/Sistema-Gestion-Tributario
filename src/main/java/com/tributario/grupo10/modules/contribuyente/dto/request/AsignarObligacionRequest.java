package com.tributario.grupo10.modules.contribuyente.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AsignarObligacionRequest(
    @NotNull
    Long contribuyenteId,

    @NotNull
    Long impuestoId,

    @NotNull
    LocalDate fechaInicio
) {}
