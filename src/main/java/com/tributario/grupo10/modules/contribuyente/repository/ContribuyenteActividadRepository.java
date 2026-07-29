package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.contribuyente.entity.ContribuyenteActividad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContribuyenteActividadRepository extends JpaRepository<ContribuyenteActividad, Long> {

    List<ContribuyenteActividad> findByContribuyenteId(Long contribuyenteId);

    boolean existsByContribuyenteIdAndActividadId(Long contribuyenteId, Long actividadId);
}
