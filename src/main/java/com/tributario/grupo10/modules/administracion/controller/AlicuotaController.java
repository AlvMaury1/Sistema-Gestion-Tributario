package com.tributario.grupo10.modules.administracion.controller;

import com.tributario.grupo10.modules.administracion.dto.request.CrearAlicuotaRequest;
import com.tributario.grupo10.modules.administracion.dto.response.AlicuotaResponse;
import com.tributario.grupo10.modules.administracion.service.AlicuotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/alicuotas")
@RequiredArgsConstructor
public class AlicuotaController {

    private final AlicuotaService alicuotaService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<AlicuotaResponse> crear(@Valid @RequestBody CrearAlicuotaRequest request) {
        AlicuotaResponse resp = alicuotaService.crear(request);
        return ResponseEntity.created(URI.create("/api/alicuotas/" + resp.id())).body(resp);
    }

    @GetMapping
    public ResponseEntity<List<AlicuotaResponse>> listarPorImpuesto(@RequestParam Long impuestoId) {
        return ResponseEntity.ok(alicuotaService.listarPorImpuesto(impuestoId));
    }

    @GetMapping("/vigente")
    public ResponseEntity<AlicuotaResponse> obtenerVigente(
        @RequestParam Long impuestoId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return ResponseEntity.ok(alicuotaService.obtenerVigente(impuestoId, fecha));
    }
}
