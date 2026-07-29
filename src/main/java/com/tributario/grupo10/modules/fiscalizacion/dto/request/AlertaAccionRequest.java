package com.tributario.grupo10.modules.fiscalizacion.dto.request;

import jakarta.validation.constraints.Size;

public record AlertaAccionRequest(
    @Size(max = 2000) String notas
) {}
