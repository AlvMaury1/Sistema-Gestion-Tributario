package com.tributario.grupo10.modules.contribuyente.dto.response;

import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;

import java.time.LocalDate;

public record PeriodoObligacionResponse(
    Long id,
    Long obligacionId,
    Short anio,
    Short numeroPeriodo,
    LocalDate fechaVencimiento,
    EstadoPeriodo estado
) {}
