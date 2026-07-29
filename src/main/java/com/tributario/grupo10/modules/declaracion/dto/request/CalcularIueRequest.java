package com.tributario.grupo10.modules.declaracion.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CalcularIueRequest(
    @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal ingresosBrutos,

    @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal costosGastosDeducibles,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal ajustesGastosNoDeducibles,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal ajustesIngresosNoGravados,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal perdidasCompensables
) {}
