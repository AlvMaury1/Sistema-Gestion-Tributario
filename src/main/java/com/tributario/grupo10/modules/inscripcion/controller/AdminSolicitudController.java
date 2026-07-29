package com.tributario.grupo10.modules.inscripcion.controller;

import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudAprobacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudObservacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudRechazoRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.AprobacionResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.NitSugeridoResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudSummary;
import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.service.AprobacionSolicitudService;
import com.tributario.grupo10.modules.inscripcion.service.SolicitudInscripcionService;
import com.tributario.grupo10.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bandeja de gestion de solicitudes para el administrador tributario.
 * Autorizacion nivel 1: ADMINISTRADOR (Spring Security).
 */
@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminSolicitudController {

    private final SolicitudInscripcionService solicitudInscripcionService;
    private final AprobacionSolicitudService aprobacionSolicitudService;

    @GetMapping
    public ResponseEntity<PageResponse<SolicitudSummary>> listar(
        @RequestParam(required = false) EstadoSolicitud estado,
        @RequestParam(required = false) String nit,
        Pageable pageable
    ) {
        return ResponseEntity.ok(solicitudInscripcionService.listar(estado, nit, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudInscripcionService.obtener(id));
    }

    @GetMapping("/{id}/nit-sugerido")
    public ResponseEntity<NitSugeridoResponse> nitSugerido(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudInscripcionService.sugerirNit(id));
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<AprobacionResponse> aprobar(
        @PathVariable Long id,
        @Valid @RequestBody SolicitudAprobacionRequest request
    ) {
        return ResponseEntity.ok(aprobacionSolicitudService.aprobar(id, request));
    }

    @PostMapping("/{id}/observar")
    public ResponseEntity<SolicitudResponse> observar(
        @PathVariable Long id,
        @Valid @RequestBody SolicitudObservacionRequest request
    ) {
        return ResponseEntity.ok(solicitudInscripcionService.observar(id, request));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudResponse> rechazar(
        @PathVariable Long id,
        @Valid @RequestBody SolicitudRechazoRequest request
    ) {
        return ResponseEntity.ok(solicitudInscripcionService.rechazar(id, request));
    }
}
