package com.tributario.grupo10.modules.inscripcion.repository;

import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SolicitudInscripcionRepository extends JpaRepository<SolicitudInscripcion, Long> {

    Optional<SolicitudInscripcion> findByNumeroTramite(String numeroTramite);

    Page<SolicitudInscripcion> findByEstado(EstadoSolicitud estado, Pageable pageable);

    Page<SolicitudInscripcion> findByEstadoAndNitSolicitadoContaining(EstadoSolicitud estado,
                                                                     String nit,
                                                                     Pageable pageable);

    Page<SolicitudInscripcion> findByNitSolicitadoContaining(String nit, Pageable pageable);
}
