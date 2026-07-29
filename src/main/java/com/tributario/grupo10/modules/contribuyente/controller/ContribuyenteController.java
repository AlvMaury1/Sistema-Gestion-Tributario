package com.tributario.grupo10.modules.contribuyente.controller;

import com.tributario.grupo10.modules.contribuyente.dto.request.ActualizarContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CambiarEstadoContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CambiarRegimenRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CrearContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResumenResponse;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import com.tributario.grupo10.modules.contribuyente.service.ContribuyenteService;
import com.tributario.grupo10.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/contribuyentes")
@RequiredArgsConstructor
public class ContribuyenteController {

    private final ContribuyenteService contribuyenteService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ContribuyenteResponse> crear(@Valid @RequestBody CrearContribuyenteRequest request) {
        ContribuyenteResponse resp = contribuyenteService.crear(request);
        return ResponseEntity.created(URI.create("/api/contribuyentes/" + resp.id())).body(resp);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ContribuyenteResponse> actualizar(@PathVariable Long id,
                                                            @Valid @RequestBody ActualizarContribuyenteRequest request) {
        return ResponseEntity.ok(contribuyenteService.actualizar(id, request));
    }

    @PatchMapping("/{id}/regimen")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ContribuyenteResponse> cambiarRegimen(@PathVariable Long id,
                                                                @Valid @RequestBody CambiarRegimenRequest request) {
        return ResponseEntity.ok(contribuyenteService.cambiarRegimen(id, request));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ContribuyenteResponse> cambiarEstado(@PathVariable Long id,
                                                               @Valid @RequestBody CambiarEstadoContribuyenteRequest request) {
        ContribuyenteResponse resp = switch (request.estado()) {
            case ACTIVO -> contribuyenteService.reactivar(id, request.fechaEfecto());
            case INACTIVO -> contribuyenteService.darDeBaja(id, request.fechaEfecto());
        };
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR','CONTRIBUYENTE')")
    public ResponseEntity<ContribuyenteResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(contribuyenteService.obtener(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<PageResponse<ContribuyenteResumenResponse>> buscar(
        @RequestParam(required = false) String nit,
        @RequestParam(required = false) String denominacion,
        @RequestParam(required = false) Long regimenId,
        @RequestParam(required = false) Long categoriaId,
        @RequestParam(required = false) EstadoContribuyente estado,
        @RequestParam(required = false) Boolean sinUsuario,
        Pageable pageable
    ) {
        return ResponseEntity.ok(contribuyenteService.buscar(nit, denominacion, regimenId, categoriaId, estado, sinUsuario, pageable));
    }
}
