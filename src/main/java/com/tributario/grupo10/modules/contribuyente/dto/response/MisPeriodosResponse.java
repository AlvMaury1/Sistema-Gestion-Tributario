package com.tributario.grupo10.modules.contribuyente.dto.response;

import java.util.List;

public record MisPeriodosResponse(
    List<MisPeriodoItemResponse> vencidas,
    List<MisPeriodoItemResponse> proximas,
    List<MisPeriodoItemResponse> alDia
) {}
