package com.tributario.grupo10.modules.declaracion.dto.request;

import jakarta.validation.constraints.NotNull;

public record AbrirDeclaracionRequest(
    @NotNull
    Long periodoObligacionId
) {}
