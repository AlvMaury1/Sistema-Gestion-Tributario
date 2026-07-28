package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PeriodoObligacionRepository extends JpaRepository<PeriodoObligacion, Long> {

    Optional<PeriodoObligacion> findByObligacionIdAndAnioAndNumeroPeriodo(Long obligacionId, Short anio, Short numeroPeriodo);

    List<PeriodoObligacion> findByObligacionIdOrderByAnioDescNumeroPeriodoDesc(Long obligacionId);

    Optional<PeriodoObligacion> findFirstByObligacionIdAndFechaVencimientoGreaterThanEqualOrderByFechaVencimientoAsc(
        Long obligacionId, LocalDate fecha
    );
}
