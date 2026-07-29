package com.tributario.grupo10.modules.fiscalizacion.dto.response;

import com.tributario.grupo10.modules.fiscalizacion.entity.TipoHallazgo;

import java.math.BigDecimal;

public record HallazgoResponse(
    Long id,
    Long ordenId,
    TipoHallazgo tipoHallazgo,
    String descripcion,
    BigDecimal montoSugerido,
    Long referenciaDeclaracionId,
    Long referenciaFacturaId
) {}
