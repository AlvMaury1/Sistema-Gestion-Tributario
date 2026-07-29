package com.tributario.grupo10.modules.pago.util;

import java.math.BigDecimal;

public record DeudaTributaria(
    BigDecimal principal,
    BigDecimal intereses,
    BigDecimal multa,
    BigDecimal total,
    long diasMora,
    BigDecimal ufvVencimiento,
    BigDecimal ufvPago
) {}
