package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarUsuarioRequest(
    @Email @Size(max = 150)
    String email,

    @Size(max = 150)
    String nombreCompleto,

    @NotNull
    Long rolId,

    @NotNull
    Boolean activo
) {}
