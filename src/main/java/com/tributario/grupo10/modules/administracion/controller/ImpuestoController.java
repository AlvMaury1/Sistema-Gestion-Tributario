package com.tributario.grupo10.modules.administracion.controller;

import com.tributario.grupo10.modules.administracion.dto.request.ActualizarImpuestoRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CrearImpuestoRequest;
import com.tributario.grupo10.modules.administracion.dto.response.ImpuestoResponse;
import com.tributario.grupo10.modules.administracion.service.ImpuestoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/impuestos")
@RequiredArgsConstructor
public class ImpuestoController {

    private final ImpuestoService impuestoService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ImpuestoResponse> crear(@Valid @RequestBody CrearImpuestoRequest request) {
        ImpuestoResponse resp = impuestoService.crear(request);
        return ResponseEntity.created(URI.create("/api/impuestos/" + resp.id())).body(resp);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ImpuestoResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody ActualizarImpuestoRequest request) {
        return ResponseEntity.ok(impuestoService.actualizar(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImpuestoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(impuestoService.obtener(id));
    }

    @GetMapping
    public ResponseEntity<List<ImpuestoResponse>> listar() {
        return ResponseEntity.ok(impuestoService.listar());
    }
}
