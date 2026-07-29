package com.tributario.grupo10.modules.fiscalizacion.dto.request;

import com.tributario.grupo10.modules.fiscalizacion.entity.TipoHallazgo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record HallazgoRequest(
    @NotNull TipoHallazgo tipoHallazgo,
    @NotBlank @Size(max = 2000) String descripcion,
    @NotNull @PositiveOrZero BigDecimal montoSugerido,
    Long referenciaDeclaracionId,
    Long referenciaFacturaId
) {}
