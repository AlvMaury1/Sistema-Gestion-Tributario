package com.tributario.grupo10.modules.contribuyente.dto.response;

import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;

import java.time.LocalDate;

public record MisPeriodoItemResponse(
    Long periodoObligacionId,
    Long obligacionId,
    Long impuestoId,
    String impuestoCodigo,
    String impuestoNombre,
    String formulario,
    Short anio,
    Short numeroPeriodo,
    LocalDate fechaVencimiento,
    EstadoPeriodo estado,
    long diasParaVencer
) {}
