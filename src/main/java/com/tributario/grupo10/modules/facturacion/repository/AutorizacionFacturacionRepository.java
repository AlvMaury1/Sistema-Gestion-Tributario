package com.tributario.grupo10.modules.facturacion.repository;

import com.tributario.grupo10.modules.facturacion.entity.AutorizacionFacturacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutorizacionFacturacionRepository extends JpaRepository<AutorizacionFacturacion, Long> {

    Optional<AutorizacionFacturacion> findFirstByContribuyenteIdAndPuntoVentaIdAndActivaTrueOrderByFechaFinDesc(
        Long contribuyenteId, Long puntoVentaId
    );
}
