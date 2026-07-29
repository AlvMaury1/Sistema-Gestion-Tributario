package com.tributario.grupo10.modules.declaracion.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ActualizarComprasRequest(
    @NotNull
    List<Long> compraFacturaIds
) {}
