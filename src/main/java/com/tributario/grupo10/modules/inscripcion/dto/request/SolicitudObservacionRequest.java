package com.tributario.grupo10.modules.inscripcion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudObservacionRequest(
    @NotBlank
    @Size(max = 2000, message = "las observaciones no pueden exceder 2000 caracteres")
    String observaciones
) {}
