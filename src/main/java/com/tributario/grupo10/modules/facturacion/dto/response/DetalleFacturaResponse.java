package com.tributario.grupo10.modules.facturacion.dto.response;

import java.math.BigDecimal;

public record DetalleFacturaResponse(
    Long id,
    Short numeroLinea,
    String descripcion,
    String unidadMedida,
    BigDecimal cantidad,
    BigDecimal precioUnitario,
    BigDecimal subtotal,
    BigDecimal descuento,
    boolean exento
) {}
