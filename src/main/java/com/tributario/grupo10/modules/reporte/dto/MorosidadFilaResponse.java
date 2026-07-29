package com.tributario.grupo10.modules.reporte.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MorosidadFilaResponse(
    Long boletaId,
    String numeroBoleta,
    Long contribuyenteId,
    String contribuyenteNit,
    String contribuyenteDenominacion,
    String impuestoCodigo,
    Short anio,
    Short numeroPeriodo,
    LocalDate fechaVencimiento,
    long diasMora,
    BigDecimal principalActualizado,
    BigDecimal intereses,
    BigDecimal multa,
    BigDecimal totalActualizado
) {}
