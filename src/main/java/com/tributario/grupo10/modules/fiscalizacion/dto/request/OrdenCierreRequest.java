package com.tributario.grupo10.modules.fiscalizacion.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrdenCierreRequest(
    @NotNull Boolean conforme,
    @Size(max = 2000) String conclusion
) {}
