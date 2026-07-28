package com.tributario.grupo10.modules.administracion.controller;

import com.tributario.grupo10.modules.administracion.dto.request.CalendarioVencimientoRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CargaCalendarioMasivaRequest;
import com.tributario.grupo10.modules.administracion.dto.response.CalendarioVencimientoResponse;
import com.tributario.grupo10.modules.administracion.service.CalendarioVencimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/calendarios")
@RequiredArgsConstructor
public class CalendarioVencimientoController {

    private final CalendarioVencimientoService calendarioService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<CalendarioVencimientoResponse> crear(@Valid @RequestBody CalendarioVencimientoRequest request) {
        return ResponseEntity.ok(calendarioService.cargar(request));
    }

    @PostMapping("/masivo")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<CalendarioVencimientoResponse>> cargarMasivo(
        @Valid @RequestBody CargaCalendarioMasivaRequest request
    ) {
        return ResponseEntity.ok(calendarioService.cargarMasivo(request));
    }

    @GetMapping
    public ResponseEntity<List<CalendarioVencimientoResponse>> listar(
        @RequestParam Long impuestoId,
        @RequestParam Short anio
    ) {
        return ResponseEntity.ok(calendarioService.listarPorImpuestoYAnio(impuestoId, anio));
    }
}
