package com.tributario.grupo10.modules.contribuyente.dto.response;

import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;

import java.time.LocalDate;

public record ObligacionResponse(
    Long id,
    Long contribuyenteId,
    Long impuestoId,
    String impuestoCodigo,
    String impuestoNombre,
    PeriodicidadImpuesto periodicidad,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    boolean vigente
) {}
