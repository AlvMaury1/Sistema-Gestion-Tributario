package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ObligacionRepository extends JpaRepository<Obligacion, Long> {

    List<Obligacion> findByContribuyenteIdAndDeletedFalseOrderByFechaInicioDesc(Long contribuyenteId);

    Optional<Obligacion> findByContribuyenteIdAndImpuestoIdAndDeletedFalse(Long contribuyenteId, Long impuestoId);

    boolean existsByContribuyenteIdAndImpuestoIdAndDeletedFalse(Long contribuyenteId, Long impuestoId);

    List<Obligacion> findByContribuyenteIdAndDeletedFalse(Long contribuyenteId);
}
