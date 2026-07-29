package com.tributario.grupo10.modules.declaracion.repository;

import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeclaracionRepository extends JpaRepository<Declaracion, Long> {

    Page<Declaracion> findByContribuyenteId(Long contribuyenteId, Pageable pageable);

    Page<Declaracion> findByContribuyenteIdAndTipo(Long contribuyenteId, TipoDeclaracion tipo, Pageable pageable);

    Optional<Declaracion> findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndEstadoNot(
        Long contribuyenteId, Long impuestoId, Short anio, Short numeroPeriodo, EstadoDeclaracion estado
    );

    List<Declaracion> findByContribuyenteIdAndTipoAndEstado(Long contribuyenteId, TipoDeclaracion tipo, EstadoDeclaracion estado);

    @Query("select coalesce(max(cast(substring(d.numeroOrden, length(:prefijo) + 1) as long)), 0) " +
        "from Declaracion d where d.numeroOrden like concat(:prefijo, '%')")
    Long maxCorrelativoPorPrefijo(@Param("prefijo") String prefijo);
}
