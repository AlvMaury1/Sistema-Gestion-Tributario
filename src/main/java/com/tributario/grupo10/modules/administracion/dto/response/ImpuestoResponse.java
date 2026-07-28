package com.tributario.grupo10.modules.administracion.dto.response;

import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;

public record ImpuestoResponse(
    Long id,
    String codigo,
    String nombre,
    String formulario,
    PeriodicidadImpuesto periodicidad,
    boolean activo
) {}
