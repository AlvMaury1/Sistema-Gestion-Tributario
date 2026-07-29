package com.tributario.grupo10.modules.inscripcion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudDocumentoRequest(
    @NotBlank
    @Pattern(regexp = "CI|POA|CROQUIS|SERVICIO_BASICO",
             message = "tipo debe ser uno de: CI, POA, CROQUIS, SERVICIO_BASICO")
    String tipo,

    @NotBlank @Size(max = 200)
    String nombreArchivo
) {}
