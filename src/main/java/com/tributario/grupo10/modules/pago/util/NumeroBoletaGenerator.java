package com.tributario.grupo10.modules.pago.util;

import com.tributario.grupo10.modules.pago.entity.BoletaContador;
import com.tributario.grupo10.modules.pago.repository.BoletaContadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class NumeroBoletaGenerator {

    private final BoletaContadorRepository contadorRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguiente() {
        int anio = LocalDate.now().getYear();
        BoletaContador contador = contadorRepository.findByAnio(anio)
            .orElseGet(() -> {
                BoletaContador nuevo = new BoletaContador();
                nuevo.setAnio(anio);
                nuevo.setUltimoNumero(0L);
                return contadorRepository.save(nuevo);
            });
        long siguiente = contador.getUltimoNumero() + 1L;
        contador.setUltimoNumero(siguiente);
        contadorRepository.save(contador);
        return "BOL-%d-%06d".formatted(anio, siguiente);
    }
}
