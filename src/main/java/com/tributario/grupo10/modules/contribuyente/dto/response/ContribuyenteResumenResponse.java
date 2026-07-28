package com.tributario.grupo10.modules.contribuyente.dto.response;

import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;

public record ContribuyenteResumenResponse(
    Long id,
    String nit,
    String denominacion,
    String regimenCodigo,
    String categoriaCodigo,
    EstadoContribuyente estado
) {}
