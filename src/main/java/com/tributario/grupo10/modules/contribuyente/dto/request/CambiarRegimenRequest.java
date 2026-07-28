package com.tributario.grupo10.modules.contribuyente.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CambiarRegimenRequest(
    @NotNull
    Long regimenId,

    Long categoriaId,

    @NotNull
    LocalDate fechaEfecto
) {}
