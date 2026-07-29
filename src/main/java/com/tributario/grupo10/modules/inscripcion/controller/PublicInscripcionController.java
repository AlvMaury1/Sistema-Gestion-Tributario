package com.tributario.grupo10.modules.inscripcion.controller;

import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudCreateRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudResponse;
import com.tributario.grupo10.modules.inscripcion.service.SolicitudInscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Endpoints publicos (sin autenticacion) para la HU-S2-01:
 *  - POST /api/public/solicitudes           envio del formulario de inscripcion
 *  - GET  /api/public/solicitudes/{tramite} consulta del estado por numero de tramite
 * SecurityConfig los expone en permitAll(). AuditProvider registra created_by=0.
 */
@RestController
@RequestMapping("/api/public/solicitudes")
@RequiredArgsConstructor
public class PublicInscripcionController {

    private final SolicitudInscripcionService solicitudInscripcionService;

    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudCreateRequest request) {
        SolicitudResponse resp = solicitudInscripcionService.crear(request);
        return ResponseEntity
            .created(URI.create("/api/public/solicitudes/" + resp.numeroTramite()))
            .body(resp);
    }

    @GetMapping("/{numeroTramite}")
    public ResponseEntity<SolicitudResponse> consultar(@PathVariable String numeroTramite) {
        return ResponseEntity.ok(solicitudInscripcionService.consultarPorNumeroTramite(numeroTramite));
    }
}
