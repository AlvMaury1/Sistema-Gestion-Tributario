package com.tributario.grupo10.modules.administracion.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "El username es obligatorio")
    @Size(min = 3, max = 60)
    String username,

    @NotBlank(message = "La password es obligatoria")
    @Size(min = 6, max = 120)
    String password
) {}
