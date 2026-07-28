package com.tributario.grupo10.modules.administracion.dto.request;

import com.tributario.grupo10.modules.administracion.entity.AmbitoFeriado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearFeriadoRequest(
    @NotNull
    LocalDate fecha,

    @NotBlank @Size(max = 150)
    String descripcion,

    @NotNull
    AmbitoFeriado ambito
) {}
