package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearAlicuotaRequest(
    @NotNull
    Long impuestoId,

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    @DecimalMax(value = "100.00", inclusive = true)
    @Digits(integer = 3, fraction = 2)
    BigDecimal porcentaje,

    @NotNull
    LocalDate fechaInicio,

    LocalDate fechaFin
) {}
