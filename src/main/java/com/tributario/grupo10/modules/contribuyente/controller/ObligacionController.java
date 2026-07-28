package com.tributario.grupo10.modules.contribuyente.controller;

import com.tributario.grupo10.modules.contribuyente.dto.request.AsignarObligacionRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CesarObligacionRequest;
import com.tributario.grupo10.modules.contribuyente.dto.response.ObligacionResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.PeriodoObligacionResponse;
import com.tributario.grupo10.modules.contribuyente.service.ObligacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/obligaciones")
@RequiredArgsConstructor
public class ObligacionController {

    private final ObligacionService obligacionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ObligacionResponse> asignar(@Valid @RequestBody AsignarObligacionRequest request) {
        ObligacionResponse resp = obligacionService.asignar(request);
        return ResponseEntity.created(URI.create("/api/obligaciones/" + resp.id())).body(resp);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ObligacionResponse> cesar(@PathVariable Long id,
                                                    @Valid @RequestBody CesarObligacionRequest request) {
        return ResponseEntity.ok(obligacionService.cesar(id, request));
    }

    @GetMapping
    public ResponseEntity<List<ObligacionResponse>> listarPorContribuyente(@RequestParam Long contribuyenteId) {
        return ResponseEntity.ok(obligacionService.listarPorContribuyente(contribuyenteId));
    }

    @GetMapping("/{id}/periodos")
    public ResponseEntity<List<PeriodoObligacionResponse>> listarPeriodos(@PathVariable Long id) {
        return ResponseEntity.ok(obligacionService.listarPeriodosDeObligacion(id));
    }
}
