package com.tributario.grupo10.modules.inscripcion.dto.request;

import com.tributario.grupo10.shared.enums.TipoDocumento;
import com.tributario.grupo10.shared.enums.TipoPersona;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record SolicitudCreateRequest(
    @NotNull
    TipoPersona tipoPersona,

    @NotNull
    TipoDocumento tipoDocumento,

    @NotBlank @Size(max = 20)
    String numeroDocumento,

    @Size(max = 3)
    String complementoCi,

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

    @NotBlank @Email @Size(max = 150)
    String email,

    @Size(max = 30)
    String telefono,

    @NotNull @Past
    LocalDate fechaInicioActividades,

    @Valid
    List<SolicitudDocumentoRequest> documentos
) {}
