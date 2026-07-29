package com.tributario.grupo10.modules.pago.util;

import com.tributario.grupo10.modules.pago.service.UfvService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class DeudaTributariaCalculator {

    private static final BigDecimal TASA_IUFV_ANUAL = new BigDecimal("0.06");
    private static final BigDecimal TASA_RECARGO = new BigDecimal("0.03");
    private static final BigDecimal FACTOR_MULTA_OMISION = new BigDecimal("0.60");
    private static final BigDecimal DIAS_ANIO = new BigDecimal("365");

    public DeudaTributaria calcular(BigDecimal tributoOmitido,
                                    LocalDate fechaVencimiento,
                                    LocalDate fechaPago,
                                    UfvService ufv) {
        BigDecimal principal = tributoOmitido == null ? BigDecimal.ZERO : tributoOmitido;
        BigDecimal ufvVenc = ufv.obtenerValor(fechaVencimiento);
        BigDecimal ufvPago = ufv.obtenerValor(fechaPago);
        long diasMora = ChronoUnit.DAYS.between(fechaVencimiento, fechaPago);

        if (principal.signum() <= 0 || diasMora <= 0) {
            BigDecimal totalSinMora = principal.setScale(2, RoundingMode.HALF_UP);
            return new DeudaTributaria(
                totalSinMora,
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                totalSinMora,
                Math.max(diasMora, 0L),
                ufvVenc,
                ufvPago
            );
        }

        BigDecimal toEnUfvVenc = principal.divide(ufvVenc, 6, RoundingMode.HALF_UP);
        BigDecimal toActualizadoBs = toEnUfvVenc.multiply(ufvPago).setScale(6, RoundingMode.HALF_UP);

        BigDecimal tasaTotal = TASA_RECARGO.add(TASA_IUFV_ANUAL);
        BigDecimal factorTiempo = BigDecimal.valueOf(diasMora).divide(DIAS_ANIO, 6, RoundingMode.HALF_UP);
        BigDecimal intereses = toActualizadoBs.multiply(tasaTotal).multiply(factorTiempo).setScale(2, RoundingMode.HALF_UP);
        BigDecimal multa = toActualizadoBs.multiply(FACTOR_MULTA_OMISION).setScale(2, RoundingMode.HALF_UP);
        BigDecimal principalActualizado = toActualizadoBs.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = principalActualizado.add(intereses).add(multa).setScale(2, RoundingMode.HALF_UP);

        return new DeudaTributaria(
            principalActualizado,
            intereses,
            multa,
            total,
            diasMora,
            ufvVenc,
            ufvPago
        );
    }
}
