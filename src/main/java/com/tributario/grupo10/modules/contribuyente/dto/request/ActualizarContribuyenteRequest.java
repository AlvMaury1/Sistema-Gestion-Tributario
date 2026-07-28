package com.tributario.grupo10.modules.contribuyente.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarContribuyenteRequest(
    @NotBlank @Size(max = 250)
    String domicilioFiscal,

    @NotNull
    Long actividadEconomicaId,

    @Email @Size(max = 150)
    String email,

    @Size(max = 30)
    String telefono
) {}
