package com.tributario.grupo10.modules.pago.dto.response;

import java.math.BigDecimal;

public record DeudaTributariaResponse(
    BigDecimal principal,
    BigDecimal intereses,
    BigDecimal multa,
    BigDecimal total,
    long diasMora,
    BigDecimal ufvVencimiento,
    BigDecimal ufvPago
) {}
