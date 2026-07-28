package com.tributario.grupo10.modules.administracion.dto.response;

import com.tributario.grupo10.modules.administracion.entity.AmbitoFeriado;

import java.time.LocalDate;

public record FeriadoResponse(
    Long id,
    LocalDate fecha,
    String descripcion,
    AmbitoFeriado ambito
) {}
