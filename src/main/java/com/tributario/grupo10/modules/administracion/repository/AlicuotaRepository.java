package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AlicuotaRepository extends JpaRepository<Alicuota, Long> {

    List<Alicuota> findByImpuestoIdOrderByFechaInicioDesc(Long impuestoId);

    @Query("""
        select a from Alicuota a
        where a.impuesto.id = :impuestoId
          and a.deleted = false
          and a.fechaInicio <= :fecha
          and (a.fechaFin is null or a.fechaFin >= :fecha)
        """)
    Optional<Alicuota> findVigenteEnFecha(@Param("impuestoId") Long impuestoId,
                                          @Param("fecha") LocalDate fecha);

    @Query("""
        select a from Alicuota a
        where a.impuesto.id = :impuestoId
          and a.deleted = false
          and (:excluirId is null or a.id <> :excluirId)
          and a.fechaInicio <= coalesce(:fechaFin, a.fechaInicio)
          and (a.fechaFin is null or a.fechaFin >= :fechaInicio)
        """)
    List<Alicuota> findSolapadas(@Param("impuestoId") Long impuestoId,
                                 @Param("fechaInicio") LocalDate fechaInicio,
                                 @Param("fechaFin") LocalDate fechaFin,
                                 @Param("excluirId") Long excluirId);
}
