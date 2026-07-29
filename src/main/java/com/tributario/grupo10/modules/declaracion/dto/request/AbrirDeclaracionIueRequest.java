package com.tributario.grupo10.modules.declaracion.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AbrirDeclaracionIueRequest(
    @NotNull @Min(2000)
    Integer anioCierre
) {}
