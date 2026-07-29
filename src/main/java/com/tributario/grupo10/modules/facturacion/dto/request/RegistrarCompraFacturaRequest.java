package com.tributario.grupo10.modules.facturacion.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarCompraFacturaRequest(
    @NotBlank @Size(max = 15)
    String emisorNit,

    @NotBlank @Size(max = 200)
    String emisorRazonSocial,

    @NotNull @Positive
    Long numeroFactura,

    @Size(max = 80)
    String autorizacionExterna,

    @NotNull @Past
    LocalDate fechaEmision,

    @NotNull @Positive @Digits(integer = 12, fraction = 2)
    BigDecimal importeTotal,

    @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal importeExento
) {}
