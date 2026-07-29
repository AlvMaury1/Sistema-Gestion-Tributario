package com.tributario.grupo10.modules.declaracion.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AbrirDeclaracionItRequest(
    @NotNull
    Long periodoObligacionId,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal iueCompensable
) {}
