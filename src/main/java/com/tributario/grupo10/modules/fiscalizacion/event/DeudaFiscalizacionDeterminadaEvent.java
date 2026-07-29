package com.tributario.grupo10.modules.fiscalizacion.event;

import java.math.BigDecimal;

public record DeudaFiscalizacionDeterminadaEvent(
    Long ordenId,
    Long contribuyenteId,
    Long alcanceImpuestoId,
    Short alcanceAnio,
    Short alcancePeriodoDesde,
    Short alcancePeriodoHasta,
    BigDecimal montoDeterminado
) {}
