package com.tributario.grupo10.modules.pago.dto.response;

import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.TipoBoleta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BoletaResponse(
    Long id,
    String numeroBoleta,
    Long contribuyenteId,
    String contribuyenteNit,
    String contribuyenteDenominacion,
    Long declaracionId,
    TipoBoleta tipoBoleta,
    Long impuestoId,
    String impuestoCodigo,
    Short anio,
    Short numeroPeriodo,
    BigDecimal importePrincipal,
    BigDecimal importeIntereses,
    BigDecimal importeMultas,
    BigDecimal importeTotal,
    LocalDate fechaVencimiento,
    LocalDateTime fechaGeneracion,
    EstadoBoleta estado,
    BigDecimal ufvVencimiento,
    BigDecimal ufvPago,
    Short diasMora,
    String qrData
) {}
