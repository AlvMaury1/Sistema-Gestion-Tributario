package com.tributario.grupo10.modules.contribuyente.dto.request;

import com.tributario.grupo10.shared.validation.NitValido;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearContribuyenteRequest(
    @NotBlank @NitValido
    String nit,

    @NotNull
    Long tipoContribuyenteId,

    @Size(max = 200)
    String razonSocial,

    @Size(max = 100)
    String nombres,

    @Size(max = 100)
    String apellidoPaterno,

    @Size(max = 100)
    String apellidoMaterno,

    @NotBlank @Size(max = 250)
    String domicilioFiscal,

    @NotNull
    Long actividadEconomicaId,

    @NotNull
    Long regimenId,

    @NotNull
    Long categoriaId,

    @Email @Size(max = 150)
    String email,

    @Size(max = 30)
    String telefono,

    @NotNull @Past
    LocalDate fechaInicioActividades
) {}
