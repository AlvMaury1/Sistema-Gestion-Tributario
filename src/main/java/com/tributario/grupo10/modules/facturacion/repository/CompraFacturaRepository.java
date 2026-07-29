package com.tributario.grupo10.modules.facturacion.repository;

import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoCompraFactura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompraFacturaRepository extends JpaRepository<CompraFactura, Long> {

    boolean existsByContribuyenteIdAndEmisorNitAndNumeroFactura(Long contribuyenteId, String emisorNit, Long numeroFactura);

    Page<CompraFactura> findByContribuyenteId(Long contribuyenteId, Pageable pageable);

    Page<CompraFactura> findByContribuyenteIdAndPeriodoAnioAndPeriodoMes(
        Long contribuyenteId, Short anio, Short mes, Pageable pageable
    );

    List<CompraFactura> findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
        Long contribuyenteId, Short anio, Short mes, EstadoCompraFactura estado
    );
}
