package com.tributario.grupo10.modules.declaracion.controller;

import com.tributario.grupo10.modules.declaracion.dto.request.AbrirDeclaracionItRequest;
import com.tributario.grupo10.modules.declaracion.dto.request.CalcularItRequest;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.service.DeclaracionItService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/declaraciones/it")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class DeclaracionItController {

    private final DeclaracionItService declaracionItService;

    @PostMapping("/abrir")
    public ResponseEntity<DeclaracionResponse> abrir(
        @RequestParam(required = false) Long contribuyenteId,
        @Valid @RequestBody AbrirDeclaracionItRequest request
    ) {
        DeclaracionResponse resp = declaracionItService.abrir(contribuyenteId, request);
        return ResponseEntity.created(URI.create("/api/declaraciones/" + resp.id())).body(resp);
    }

    @PostMapping("/{id}/calcular")
    public ResponseEntity<DeclaracionResponse> calcular(
        @PathVariable Long id,
        @Valid @RequestBody(required = false) CalcularItRequest request
    ) {
        return ResponseEntity.ok(declaracionItService.calcular(id, request));
    }

    @PostMapping("/{id}/presentar")
    public ResponseEntity<DeclaracionResponse> presentar(@PathVariable Long id) {
        return ResponseEntity.ok(declaracionItService.presentar(id));
    }
}
