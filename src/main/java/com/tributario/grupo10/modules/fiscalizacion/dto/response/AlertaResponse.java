package com.tributario.grupo10.modules.fiscalizacion.dto.response;

import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoAlerta;
import com.tributario.grupo10.modules.fiscalizacion.entity.ReglaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.SeveridadAlerta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlertaResponse(
    Long id,
    ReglaInconsistencia regla,
    Long contribuyenteId,
    String contribuyenteNit,
    String contribuyenteDenominacion,
    Long impuestoId,
    String impuestoCodigo,
    Short anio,
    Short numeroPeriodo,
    SeveridadAlerta severidad,
    BigDecimal diferencia,
    String detalle,
    EstadoAlerta estado,
    LocalDateTime fechaDeteccion,
    String notas
) {}
