package com.tributario.grupo10.modules.declaracion.dto.response;

import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeclaracionResumenResponse(
    Long id,
    String numeroOrden,
    TipoDeclaracion tipo,
    String formulario,
    Short anio,
    Short numeroPeriodo,
    BigDecimal impuestoDeterminado,
    EstadoDeclaracion estado,
    LocalDateTime fechaPresentacion
) {}
