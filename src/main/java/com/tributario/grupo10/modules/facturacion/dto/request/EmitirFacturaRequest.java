package com.tributario.grupo10.modules.facturacion.dto.request;

import com.tributario.grupo10.modules.facturacion.entity.TipoFactura;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record EmitirFacturaRequest(
    @NotNull
    Long puntoVentaId,

    TipoFactura tipo,

    LocalDateTime fechaEmision,

    @NotBlank @Size(max = 15)
    String receptorNit,

    @NotBlank @Size(max = 200)
    String receptorRazonSocial,

    @Size(max = 30)
    String receptorDocumento,

    @NotEmpty
    @Valid
    List<DetalleFacturaRequest> detalles
) {}
