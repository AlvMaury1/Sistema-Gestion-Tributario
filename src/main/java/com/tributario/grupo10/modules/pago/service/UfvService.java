package com.tributario.grupo10.modules.pago.service;

import com.tributario.grupo10.modules.pago.entity.UfvValor;
import com.tributario.grupo10.modules.pago.repository.UfvValorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UfvService {

    public static final BigDecimal UFV_POR_DEFECTO = new BigDecimal("2.31000");

    private final UfvValorRepository ufvValorRepository;

    @Transactional(readOnly = true)
    public BigDecimal obtenerValor(LocalDate fecha) {
        return ufvValorRepository.findTopByFechaLessThanEqualOrderByFechaDesc(fecha)
            .map(UfvValor::getValor)
            .orElse(UFV_POR_DEFECTO);
    }
}
