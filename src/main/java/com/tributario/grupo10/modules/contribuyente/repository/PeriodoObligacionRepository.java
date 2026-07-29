package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PeriodoObligacionRepository extends JpaRepository<PeriodoObligacion, Long> {

    Optional<PeriodoObligacion> findByObligacionIdAndAnioAndNumeroPeriodo(Long obligacionId, Short anio, Short numeroPeriodo);

    List<PeriodoObligacion> findByObligacionIdOrderByAnioDescNumeroPeriodoDesc(Long obligacionId);

    Optional<PeriodoObligacion> findFirstByObligacionIdAndFechaVencimientoGreaterThanEqualOrderByFechaVencimientoAsc(
        Long obligacionId, LocalDate fecha
    );

    @Query("""
        select p from PeriodoObligacion p
        where p.obligacion.contribuyente.id = :contribuyenteId
          and p.obligacion.deleted = false
        order by p.fechaVencimiento asc
        """)
    List<PeriodoObligacion> findByContribuyenteId(@Param("contribuyenteId") Long contribuyenteId);
}
