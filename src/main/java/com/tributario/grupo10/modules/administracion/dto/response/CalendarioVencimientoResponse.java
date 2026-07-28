package com.tributario.grupo10.modules.administracion.dto.response;

import java.time.LocalDate;

public record CalendarioVencimientoResponse(
    Long id,
    Long impuestoId,
    String impuestoCodigo,
    Short anio,
    Short numeroPeriodo,
    Short digitoNit,
    LocalDate fechaVencimiento
) {}
