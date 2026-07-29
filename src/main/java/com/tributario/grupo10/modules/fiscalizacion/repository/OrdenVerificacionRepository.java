package com.tributario.grupo10.modules.fiscalizacion.repository;

import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoOrdenVerificacion;
import com.tributario.grupo10.modules.fiscalizacion.entity.OrdenVerificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrdenVerificacionRepository extends JpaRepository<OrdenVerificacion, Long> {

    Page<OrdenVerificacion> findByFiscalizadorId(Long fiscalizadorId, Pageable pageable);

    @Query("""
        select o from OrdenVerificacion o
        where o.fiscalizador.id = :fiscalizadorId
          and o.contribuyente.id = :contribuyenteId
          and o.alcanceImpuesto.id = :impuestoId
          and o.alcanceAnio = :anio
          and o.alcancePeriodoDesde <= :periodo
          and o.alcancePeriodoHasta >= :periodo
          and o.estado in :estados
        """)
    List<OrdenVerificacion> buscarAlcance(@Param("fiscalizadorId") Long fiscalizadorId,
                                          @Param("contribuyenteId") Long contribuyenteId,
                                          @Param("impuestoId") Long impuestoId,
                                          @Param("anio") Short anio,
                                          @Param("periodo") Short periodo,
                                          @Param("estados") List<EstadoOrdenVerificacion> estados);

    @Query("""
        select o from OrdenVerificacion o
        where (:fiscalizadorId is null or o.fiscalizador.id = :fiscalizadorId)
          and (:estado is null or o.estado = :estado)
        """)
    Page<OrdenVerificacion> buscar(@Param("fiscalizadorId") Long fiscalizadorId,
                                   @Param("estado") EstadoOrdenVerificacion estado,
                                   Pageable pageable);
}
