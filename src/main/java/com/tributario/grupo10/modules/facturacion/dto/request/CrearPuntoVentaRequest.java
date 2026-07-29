package com.tributario.grupo10.modules.facturacion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CrearPuntoVentaRequest(
    @NotNull @PositiveOrZero
    Short numero,

    @NotBlank @Size(max = 100)
    String nombre,

    @NotBlank @Size(max = 250)
    String direccion
) {}
