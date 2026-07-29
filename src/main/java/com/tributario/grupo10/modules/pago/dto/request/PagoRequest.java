package com.tributario.grupo10.modules.pago.dto.request;

import com.tributario.grupo10.modules.pago.entity.MetodoPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PagoRequest(
    @NotNull MetodoPago metodoPago,
    @Size(max = 80) String referencia
) {}
