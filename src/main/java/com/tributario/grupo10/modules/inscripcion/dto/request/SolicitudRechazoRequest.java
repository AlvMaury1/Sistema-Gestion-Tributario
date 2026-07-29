package com.tributario.grupo10.modules.inscripcion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudRechazoRequest(
    @NotBlank
    @Size(max = 2000, message = "el motivo del rechazo no puede exceder 2000 caracteres")
    String motivo
) {}
