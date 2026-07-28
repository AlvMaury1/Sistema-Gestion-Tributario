package com.tributario.grupo10.modules.contribuyente.dto.request;

import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CambiarEstadoContribuyenteRequest(
    @NotNull
    EstadoContribuyente estado,

    @NotNull
    LocalDate fechaEfecto
) {}
