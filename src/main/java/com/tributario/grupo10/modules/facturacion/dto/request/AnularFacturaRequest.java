package com.tributario.grupo10.modules.facturacion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnularFacturaRequest(
    @NotBlank @Size(max = 250)
    String motivo
) {}
