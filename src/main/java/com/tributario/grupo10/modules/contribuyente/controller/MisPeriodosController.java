package com.tributario.grupo10.modules.contribuyente.controller;

import com.tributario.grupo10.modules.contribuyente.dto.response.MisPeriodosResponse;
import com.tributario.grupo10.modules.contribuyente.service.MisPeriodosService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mis-periodos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CONTRIBUYENTE')")
public class MisPeriodosController {

    private final MisPeriodosService misPeriodosService;

    @GetMapping
    public ResponseEntity<MisPeriodosResponse> misPeriodos() {
        return ResponseEntity.ok(misPeriodosService.obtenerMisPeriodos());
    }
}
