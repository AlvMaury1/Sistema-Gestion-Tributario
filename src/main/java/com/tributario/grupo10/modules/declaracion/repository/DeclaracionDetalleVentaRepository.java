package com.tributario.grupo10.modules.declaracion.repository;

import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeclaracionDetalleVentaRepository extends JpaRepository<DeclaracionDetalleVenta, Long> {

    List<DeclaracionDetalleVenta> findByDeclaracionId(Long declaracionId);

    boolean existsByFacturaId(Long facturaId);

    void deleteByDeclaracionId(Long declaracionId);
}
