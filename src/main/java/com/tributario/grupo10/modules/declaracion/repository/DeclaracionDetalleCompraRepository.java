package com.tributario.grupo10.modules.declaracion.repository;

import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeclaracionDetalleCompraRepository extends JpaRepository<DeclaracionDetalleCompra, Long> {

    List<DeclaracionDetalleCompra> findByDeclaracionId(Long declaracionId);

    void deleteByDeclaracionId(Long declaracionId);
}
