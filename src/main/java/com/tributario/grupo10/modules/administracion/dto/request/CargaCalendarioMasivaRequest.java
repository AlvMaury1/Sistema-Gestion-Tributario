package com.tributario.grupo10.modules.administracion.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CargaCalendarioMasivaRequest(
    @Valid @NotEmpty
    List<CalendarioVencimientoRequest> items
) {}
