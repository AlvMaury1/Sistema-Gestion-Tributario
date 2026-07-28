package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordRequest(
    @NotBlank @Size(min = 8, max = 120)
    String password
) {}
