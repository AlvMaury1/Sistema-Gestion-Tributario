package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarImpuestoRequest(
    @NotBlank @Size(max = 100)
    String nombre,

    @NotBlank @Size(max = 20)
    String formulario,

    @NotNull
    Boolean activo
) {}
