package com.tributario.grupo10.modules.fiscalizacion.dto.response;

import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoOrdenVerificacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
    Long id,
    String numero,
    Long fiscalizadorId,
    String fiscalizadorUsername,
    Long contribuyenteId,
    String contribuyenteNit,
    String contribuyenteDenominacion,
    Long alcanceImpuestoId,
    String alcanceImpuestoCodigo,
    Short alcanceAnio,
    Short alcancePeriodoDesde,
    Short alcancePeriodoHasta,
    EstadoOrdenVerificacion estado,
    LocalDateTime fechaEmision,
    LocalDateTime fechaCierre,
    String conclusion,
    BigDecimal montoDeterminado,
    Long alertaOrigenId,
    List<HallazgoResponse> hallazgos
) {}
