package com.tributario.grupo10.modules.facturacion.repository;

import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    Optional<Factura> findByCuf(String cuf);

    Page<Factura> findByContribuyenteId(Long contribuyenteId, Pageable pageable);

    Page<Factura> findByContribuyenteIdAndPeriodoAnioAndPeriodoMes(
        Long contribuyenteId, Short anio, Short mes, Pageable pageable
    );

    @Query("""
        select coalesce(max(f.numero), 0) from Factura f
        where f.puntoVenta.id = :puntoVentaId
        """)
    Long findMaxNumeroByPuntoVenta(@Param("puntoVentaId") Long puntoVentaId);

    List<Factura> findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
        Long contribuyenteId, Short anio, Short mes, EstadoFactura estado
    );

    long countByContribuyenteIdAndPeriodoAnioAndPeriodoMes(
        Long contribuyenteId, Short anio, Short mes
    );
}
