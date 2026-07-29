package com.tributario.grupo10.modules.facturacion.dto.response;

import com.tributario.grupo10.modules.facturacion.entity.EstadoCompraFactura;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraFacturaResponse(
    Long id,
    Long contribuyenteId,
    String emisorNit,
    String emisorRazonSocial,
    Long numeroFactura,
    String autorizacionExterna,
    LocalDate fechaEmision,
    Short periodoAnio,
    Short periodoMes,
    BigDecimal importeTotal,
    BigDecimal importeExento,
    BigDecimal importeBaseIva,
    BigDecimal importeIva,
    EstadoCompraFactura estado
) {}
