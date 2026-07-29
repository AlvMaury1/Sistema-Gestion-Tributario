package com.tributario.grupo10.modules.fiscalizacion.repository;

import com.tributario.grupo10.modules.fiscalizacion.entity.AlertaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoAlerta;
import com.tributario.grupo10.modules.fiscalizacion.entity.ReglaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.SeveridadAlerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AlertaInconsistenciaRepository extends JpaRepository<AlertaInconsistencia, Long> {

    Optional<AlertaInconsistencia> findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndReglaAndEstado(
        Long contribuyenteId, Long impuestoId, Short anio, Short numeroPeriodo,
        ReglaInconsistencia regla, EstadoAlerta estado
    );

    @Query("""
        select a from AlertaInconsistencia a
        where (:regla is null or a.regla = :regla)
          and (:severidad is null or a.severidad = :severidad)
          and (:estado is null or a.estado = :estado)
          and (:contribuyenteId is null or a.contribuyente.id = :contribuyenteId)
        """)
    Page<AlertaInconsistencia> buscar(@Param("regla") ReglaInconsistencia regla,
                                      @Param("severidad") SeveridadAlerta severidad,
                                      @Param("estado") EstadoAlerta estado,
                                      @Param("contribuyenteId") Long contribuyenteId,
                                      Pageable pageable);
}
