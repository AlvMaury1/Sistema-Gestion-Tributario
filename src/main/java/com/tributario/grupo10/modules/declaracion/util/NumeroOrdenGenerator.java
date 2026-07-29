package com.tributario.grupo10.modules.declaracion.util;

import com.tributario.grupo10.modules.declaracion.entity.NumeroOrdenContador;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.declaracion.repository.NumeroOrdenContadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class NumeroOrdenGenerator {

    private final NumeroOrdenContadorRepository contadorRepository;
    private final DeclaracionRepository declaracionRepository;

    public String siguiente() {
        return siguientePara(LocalDate.now().getYear());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguientePara(int anio) {
        String prefijo = "DDJJ-%d-".formatted(anio);
        NumeroOrdenContador contador = contadorRepository.findByAnio(anio)
            .orElseGet(() -> {
                NumeroOrdenContador nuevo = new NumeroOrdenContador();
                nuevo.setAnio(anio);
                nuevo.setUltimoNumero(declaracionRepository.maxCorrelativoPorPrefijo(prefijo));
                return contadorRepository.save(nuevo);
            });
        Long maxExistente = declaracionRepository.maxCorrelativoPorPrefijo(prefijo);
        long base = Math.max(contador.getUltimoNumero(), maxExistente == null ? 0L : maxExistente);
        long siguiente = base + 1L;
        contador.setUltimoNumero(siguiente);
        contadorRepository.save(contador);
        return "%s%06d".formatted(prefijo, siguiente);
    }
}
