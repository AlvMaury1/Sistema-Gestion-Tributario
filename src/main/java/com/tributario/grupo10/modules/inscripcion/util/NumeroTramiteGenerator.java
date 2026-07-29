package com.tributario.grupo10.modules.inscripcion.util;

import com.tributario.grupo10.modules.inscripcion.entity.TramiteContador;
import com.tributario.grupo10.modules.inscripcion.repository.TramiteContadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Genera numeros de tramite correlativos con formato SOL-YYYY-NNNNNN.
 *
 * Usa un lock pesimista sobre la fila del anio actual, en la MISMA transaccion
 * del servicio que crea la solicitud (Propagation.MANDATORY), para garantizar
 * unicidad sin condiciones de carrera. Reemplazable por SEQUENCE de Postgres
 * en produccion si se prefiere.
 */
@Component
@RequiredArgsConstructor
public class NumeroTramiteGenerator {

    private final TramiteContadorRepository contadorRepository;

    public String siguiente() {
        return siguientePara(LocalDate.now().getYear());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguientePara(int anio) {
        TramiteContador contador = contadorRepository.findByAnio(anio)
            .orElseGet(() -> {
                TramiteContador nuevo = new TramiteContador();
                nuevo.setAnio(anio);
                nuevo.setUltimoNumero(0L);
                return contadorRepository.save(nuevo);
            });

        long siguiente = contador.getUltimoNumero() + 1L;
        contador.setUltimoNumero(siguiente);
        contadorRepository.save(contador);

        return "SOL-%d-%06d".formatted(anio, siguiente);
    }

    /**
     * Formatea un par (anio, numero) al numero de tramite. Util para tests o
     * consumidores que ya tienen ambos valores.
     */
    public static String formatear(int anio, long numero) {
        return "SOL-%d-%06d".formatted(anio, numero);
    }
}
