package com.tributario.grupo10.modules.pago.dto.response;

import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.TipoBoleta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BoletaSummary(
    Long id,
    String numeroBoleta,
    Long contribuyenteId,
    String contribuyenteNit,
    TipoBoleta tipoBoleta,
    String impuestoCodigo,
    Short anio,
    Short numeroPeriodo,
    BigDecimal importeTotal,
    LocalDate fechaVencimiento,
    EstadoBoleta estado
) {}
