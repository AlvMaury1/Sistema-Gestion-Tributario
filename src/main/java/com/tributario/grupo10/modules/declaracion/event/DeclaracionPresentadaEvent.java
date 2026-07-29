package com.tributario.grupo10.modules.declaracion.event;

import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeclaracionPresentadaEvent(
    Long declaracionId,
    Long contribuyenteId,
    Long impuestoId,
    TipoDeclaracion tipo,
    Short anio,
    Short numeroPeriodo,
    String numeroOrden,
    BigDecimal impuestoDeterminado,
    LocalDateTime fechaPresentacion
) {}
