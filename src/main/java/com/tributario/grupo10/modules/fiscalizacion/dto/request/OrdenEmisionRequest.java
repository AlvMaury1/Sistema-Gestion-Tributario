package com.tributario.grupo10.modules.fiscalizacion.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrdenEmisionRequest(
    @NotNull Long fiscalizadorId,
    @NotNull Long contribuyenteId,
    @NotNull Long alcanceImpuestoId,
    @NotNull @Min(2000) @Max(2100) Short alcanceAnio,
    @NotNull @Min(1) @Max(12) Short alcancePeriodoDesde,
    @NotNull @Min(1) @Max(12) Short alcancePeriodoHasta,
    Long alertaOrigenId
) {}
