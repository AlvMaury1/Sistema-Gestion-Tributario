package com.tributario.grupo10.modules.facturacion.dto.response;

import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;
import com.tributario.grupo10.modules.facturacion.entity.TipoFactura;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FacturaResponse(
    Long id,
    Long contribuyenteId,
    String contribuyenteNit,
    String contribuyenteRazonSocial,
    Long puntoVentaId,
    Short puntoVentaNumero,
    TipoFactura tipo,
    Long numero,
    LocalDateTime fechaEmision,
    Short periodoAnio,
    Short periodoMes,
    String receptorNit,
    String receptorRazonSocial,
    String receptorDocumento,
    String moneda,
    BigDecimal tipoCambio,
    BigDecimal subtotal,
    BigDecimal descuento,
    BigDecimal importeBaseIva,
    BigDecimal importeExento,
    BigDecimal importeIva,
    BigDecimal total,
    String cuf,
    String qrUrl,
    EstadoFactura estado,
    LocalDateTime fechaAnulacion,
    String motivoAnulacion,
    List<DetalleFacturaResponse> detalles
) {}
