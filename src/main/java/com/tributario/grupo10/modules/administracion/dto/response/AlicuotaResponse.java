package com.tributario.grupo10.modules.administracion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlicuotaResponse(
    Long id,
    Long impuestoId,
    String impuestoCodigo,
    BigDecimal porcentaje,
    LocalDate fechaInicio,
    LocalDate fechaFin
) {}
