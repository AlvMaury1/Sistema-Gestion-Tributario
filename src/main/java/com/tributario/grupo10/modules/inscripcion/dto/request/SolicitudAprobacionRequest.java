package com.tributario.grupo10.modules.inscripcion.dto.request;

import com.tributario.grupo10.shared.enums.CierreGestion;
import com.tributario.grupo10.shared.enums.GerenciaDistrital;
import com.tributario.grupo10.shared.validation.NitValido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SolicitudAprobacionRequest(
    @NotBlank @NitValido
    String nitAsignado,

    @NotNull
    Long regimenId,

    @NotNull
    Long categoriaId,

    @NotNull
    CierreGestion cierreGestion,

    @NotNull
    GerenciaDistrital gerenciaDistrital,

    @NotEmpty(message = "debe asignar al menos una actividad economica")
    @Valid
    List<SolicitudActividadRequest> actividades,

    @Size(max = 60)
    String usernameSugerido,

    @Size(max = 500)
    String comentarioInterno
) {

}
