package com.tributario.grupo10.modules.fiscalizacion.dto.response;

public record MotorResultadoResponse(
    int alertasCreadas,
    int alertasExistentes,
    int totalEvaluado
) {}
