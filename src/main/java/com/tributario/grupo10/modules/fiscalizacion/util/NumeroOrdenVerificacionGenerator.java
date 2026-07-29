package com.tributario.grupo10.modules.fiscalizacion.util;

import com.tributario.grupo10.modules.fiscalizacion.entity.OrdenContador;
import com.tributario.grupo10.modules.fiscalizacion.repository.OrdenContadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class NumeroOrdenVerificacionGenerator {

    private final OrdenContadorRepository contadorRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguiente() {
        int anio = LocalDate.now().getYear();
        OrdenContador contador = contadorRepository.findByAnio(anio)
            .orElseGet(() -> {
                OrdenContador nuevo = new OrdenContador();
                nuevo.setAnio(anio);
                nuevo.setUltimoNumero(0L);
                return contadorRepository.save(nuevo);
            });
        long siguiente = contador.getUltimoNumero() + 1L;
        contador.setUltimoNumero(siguiente);
        contadorRepository.save(contador);
        return "OV-%d-%04d".formatted(anio, siguiente);
    }
}
