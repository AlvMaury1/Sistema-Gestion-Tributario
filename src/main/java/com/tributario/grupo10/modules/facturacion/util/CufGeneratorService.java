package com.tributario.grupo10.modules.facturacion.util;

import com.tributario.grupo10.modules.facturacion.entity.ModalidadFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.TipoFactura;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class CufGeneratorService {

    private static final DateTimeFormatter FORMATO_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final int TIPO_DOCUMENTO_SECTOR = 1;
    private static final int TIPO_EMISION = 1;

    public String generar(String nitEmisor,
                          LocalDateTime fechaEmision,
                          Short sucursal,
                          ModalidadFacturacion modalidad,
                          TipoFactura tipoFactura,
                          Long numeroFactura,
                          Short puntoVenta) {
        String cadena = "%s%s%d%d%d%d%d%d%d".formatted(
            nitEmisor,
            fechaEmision.format(FORMATO_TIMESTAMP),
            sucursal == null ? 0 : sucursal.intValue(),
            modalidad.ordinal() + 1,
            TIPO_EMISION,
            tipoFactura.ordinal() + 1,
            TIPO_DOCUMENTO_SECTOR,
            numeroFactura,
            puntoVenta == null ? 0 : puntoVenta.intValue()
        );
        String hex = new BigInteger(cadena).toString(16).toUpperCase();
        int digitoVerificador = calcularDigitoModulo11(cadena);
        return hex + digitoVerificador;
    }

    private int calcularDigitoModulo11(String numeros) {
        int suma = 0;
        int peso = 2;
        for (int i = numeros.length() - 1; i >= 0; i--) {
            int digito = Character.digit(numeros.charAt(i), 10);
            if (digito < 0) continue;
            suma += digito * peso;
            peso = peso == 7 ? 2 : peso + 1;
        }
        int resto = suma % 11;
        int dv = 11 - resto;
        if (dv >= 10) return 0;
        return dv;
    }
}
