package com.tributario.grupo10.modules.pago.repository;

import com.tributario.grupo10.modules.pago.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByBoletaId(Long boletaId);

    List<Pago> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta);
}
