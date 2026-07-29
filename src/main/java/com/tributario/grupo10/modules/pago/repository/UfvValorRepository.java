package com.tributario.grupo10.modules.pago.repository;

import com.tributario.grupo10.modules.pago.entity.UfvValor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface UfvValorRepository extends JpaRepository<UfvValor, LocalDate> {

    Optional<UfvValor> findTopByFechaLessThanEqualOrderByFechaDesc(LocalDate fecha);
}
