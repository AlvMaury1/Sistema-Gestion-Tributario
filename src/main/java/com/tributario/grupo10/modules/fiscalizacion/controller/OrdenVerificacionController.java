package com.tributario.grupo10.modules.fiscalizacion.controller;

import com.tributario.grupo10.modules.fiscalizacion.dto.request.HallazgoRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.request.OrdenCierreRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.request.OrdenEmisionRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.HallazgoResponse;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.OrdenResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoOrdenVerificacion;
import com.tributario.grupo10.modules.fiscalizacion.service.OrdenVerificacionService;
import com.tributario.grupo10.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/fiscalizacion/ordenes")
@RequiredArgsConstructor
public class OrdenVerificacionController {

    private final OrdenVerificacionService ordenService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<OrdenResponse> emitir(@Valid @RequestBody OrdenEmisionRequest req) {
        OrdenResponse resp = ordenService.emitir(req);
        return ResponseEntity.created(URI.create("/api/fiscalizacion/ordenes/" + resp.id())).body(resp);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<PageResponse<OrdenResponse>> listar(
        @RequestParam(required = false) EstadoOrdenVerificacion estado,
        Pageable pageable
    ) {
        return ResponseEntity.ok(ordenService.listar(estado, pageable));
    }

    @GetMapping("/mis")
    @PreAuthorize("hasRole('FISCALIZADOR')")
    public ResponseEntity<PageResponse<OrdenResponse>> misOrdenes(Pageable pageable) {
        return ResponseEntity.ok(ordenService.misOrdenes(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<OrdenResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ordenService.obtener(id));
    }

    @PostMapping("/{id}/hallazgos")
    @PreAuthorize("hasRole('FISCALIZADOR')")
    public ResponseEntity<HallazgoResponse> registrarHallazgo(@PathVariable Long id,
                                                              @Valid @RequestBody HallazgoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenService.registrarHallazgo(id, req));
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasRole('FISCALIZADOR')")
    public ResponseEntity<OrdenResponse> cerrar(@PathVariable Long id,
                                                @Valid @RequestBody OrdenCierreRequest req) {
        return ResponseEntity.ok(ordenService.cerrar(id, req));
    }
}
