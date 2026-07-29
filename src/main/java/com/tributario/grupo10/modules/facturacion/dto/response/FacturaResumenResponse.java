package com.tributario.grupo10.modules.facturacion.dto.response;

import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FacturaResumenResponse(
    Long id,
    Long numero,
    LocalDateTime fechaEmision,
    Short periodoAnio,
    Short periodoMes,
    String receptorNit,
    String receptorRazonSocial,
    BigDecimal total,
    BigDecimal importeIva,
    String cuf,
    EstadoFactura estado
) {}
