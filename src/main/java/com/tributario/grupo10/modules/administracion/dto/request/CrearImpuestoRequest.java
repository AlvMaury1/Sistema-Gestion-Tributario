package com.tributario.grupo10.modules.administracion.dto.request;

import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearImpuestoRequest(
    @NotBlank @Size(max = 20)
    String codigo,

    @NotBlank @Size(max = 100)
    String nombre,

    @NotBlank @Size(max = 20)
    String formulario,

    @NotNull
    PeriodicidadImpuesto periodicidad
) {}
