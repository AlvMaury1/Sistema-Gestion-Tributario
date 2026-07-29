package com.tributario.grupo10.modules.facturacion.dto.response;

import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VerificacionFacturaPublicaResponse(
    String cuf,
    Long numero,
    LocalDateTime fechaEmision,
    String emisorNit,
    String emisorRazonSocial,
    String receptorNit,
    String receptorRazonSocial,
    BigDecimal subtotal,
    BigDecimal importeBaseIva,
    BigDecimal importeIva,
    BigDecimal total,
    String moneda,
    EstadoFactura estado
) {}
