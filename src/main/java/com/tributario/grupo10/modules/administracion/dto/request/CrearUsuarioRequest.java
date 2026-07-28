package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearUsuarioRequest(
    @NotBlank @Size(min = 3, max = 60)
    String username,

    @NotBlank @Size(min = 8, max = 120)
    String password,

    @Email @Size(max = 150)
    String email,

    @Size(max = 150)
    String nombreCompleto,

    @NotNull
    Long rolId,

    Long contribuyenteId
) {}
