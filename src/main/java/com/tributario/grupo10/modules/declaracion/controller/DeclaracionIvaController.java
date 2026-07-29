package com.tributario.grupo10.modules.declaracion.controller;

import com.tributario.grupo10.modules.declaracion.dto.request.AbrirDeclaracionRequest;
import com.tributario.grupo10.modules.declaracion.dto.request.ActualizarComprasRequest;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.service.DeclaracionIvaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/declaraciones/iva")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class DeclaracionIvaController {

    private final DeclaracionIvaService declaracionIvaService;

    @PostMapping("/abrir")
    public ResponseEntity<DeclaracionResponse> abrir(
        @RequestParam(required = false) Long contribuyenteId,
        @Valid @RequestBody AbrirDeclaracionRequest request
    ) {
        DeclaracionResponse resp = declaracionIvaService.abrir(contribuyenteId, request);
        return ResponseEntity.created(URI.create("/api/declaraciones/" + resp.id())).body(resp);
    }

    @PutMapping("/{id}/compras")
    public ResponseEntity<DeclaracionResponse> actualizarCompras(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarComprasRequest request
    ) {
        return ResponseEntity.ok(declaracionIvaService.actualizarCompras(id, request));
    }

    @PostMapping("/{id}/calcular")
    public ResponseEntity<DeclaracionResponse> calcular(@PathVariable Long id) {
        return ResponseEntity.ok(declaracionIvaService.calcular(id));
    }

    @PostMapping("/{id}/presentar")
    public ResponseEntity<DeclaracionResponse> presentar(@PathVariable Long id) {
        return ResponseEntity.ok(declaracionIvaService.presentar(id));
    }
}
