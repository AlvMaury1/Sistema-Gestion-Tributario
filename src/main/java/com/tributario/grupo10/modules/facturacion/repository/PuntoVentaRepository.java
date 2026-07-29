package com.tributario.grupo10.modules.facturacion.repository;

import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PuntoVentaRepository extends JpaRepository<PuntoVenta, Long> {

    List<PuntoVenta> findByContribuyenteIdAndDeletedFalse(Long contribuyenteId);

    Optional<PuntoVenta> findByContribuyenteIdAndNumero(Long contribuyenteId, Short numero);
}
