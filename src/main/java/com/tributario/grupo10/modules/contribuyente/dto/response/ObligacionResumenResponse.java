package com.tributario.grupo10.modules.contribuyente.dto.response;

import java.time.LocalDate;

public record ObligacionResumenResponse(
    Long id,
    String impuestoCodigo,
    String impuestoNombre,
    String periodicidad,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    LocalDate proximoVencimiento
) {}
