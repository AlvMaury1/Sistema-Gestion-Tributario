package com.tributario.grupo10.modules.pago.dto.response;

import com.tributario.grupo10.modules.pago.entity.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
    Long id,
    Long boletaId,
    String numeroBoleta,
    LocalDateTime fechaPago,
    MetodoPago metodoPago,
    String referencia,
    BigDecimal importe,
    Long procesadoPor
) {}
