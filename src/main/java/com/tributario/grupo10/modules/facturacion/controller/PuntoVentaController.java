package com.tributario.grupo10.modules.facturacion.controller;

import com.tributario.grupo10.modules.facturacion.dto.request.CrearPuntoVentaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.PuntoVentaResponse;
import com.tributario.grupo10.modules.facturacion.service.PuntoVentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contribuyentes/{contribuyenteId}/puntos-venta")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class PuntoVentaController {

    private final PuntoVentaService puntoVentaService;

    @PostMapping
    public ResponseEntity<PuntoVentaResponse> crear(
        @PathVariable Long contribuyenteId,
        @Valid @RequestBody CrearPuntoVentaRequest request
    ) {
        PuntoVentaResponse resp = puntoVentaService.crear(contribuyenteId, request);
        return ResponseEntity
            .created(URI.create("/api/contribuyentes/" + contribuyenteId + "/puntos-venta/" + resp.id()))
            .body(resp);
    }

    @GetMapping
    public ResponseEntity<List<PuntoVentaResponse>> listar(@PathVariable Long contribuyenteId) {
        return ResponseEntity.ok(puntoVentaService.listar(contribuyenteId));
    }
}
