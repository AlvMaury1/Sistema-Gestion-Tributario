package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.constraints.NotNull;

public record ToggleUsuarioRequest(
    @NotNull Boolean active
) {}
