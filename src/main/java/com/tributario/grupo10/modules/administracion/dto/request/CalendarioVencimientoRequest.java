package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CalendarioVencimientoRequest(
    @NotNull
    Long impuestoId,

    @NotNull @Min(2000) @Max(2100)
    Short anio,

    @NotNull @Min(1) @Max(12)
    Short numeroPeriodo,

    @NotNull @Min(0) @Max(9)
    Short digitoNit,

    @NotNull
    LocalDate fechaVencimiento
) {}
