package com.tributario.grupo10.modules.facturacion.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DetalleFacturaRequest(
    @NotBlank @Size(max = 250)
    String descripcion,

    @Size(max = 20)
    String unidadMedida,

    @NotNull @Positive @Digits(integer = 10, fraction = 4)
    BigDecimal cantidad,

    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 4)
    BigDecimal precioUnitario,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal descuento,

    Boolean exento
) {}
