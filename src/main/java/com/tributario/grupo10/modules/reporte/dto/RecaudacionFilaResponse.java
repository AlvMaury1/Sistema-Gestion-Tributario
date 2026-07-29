package com.tributario.grupo10.modules.reporte.dto;

import java.math.BigDecimal;

public record RecaudacionFilaResponse(
    Short anio,
    Short numeroPeriodo,
    String impuestoCodigo,
    BigDecimal recaudado,
    BigDecimal periodoAnterior,
    BigDecimal variacionPorcentual
) {}
