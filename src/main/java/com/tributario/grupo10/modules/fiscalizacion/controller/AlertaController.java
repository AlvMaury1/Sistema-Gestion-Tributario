package com.tributario.grupo10.modules.fiscalizacion.controller;

import com.tributario.grupo10.modules.fiscalizacion.dto.request.AlertaAccionRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.AlertaResponse;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.MotorResultadoResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoAlerta;
import com.tributario.grupo10.modules.fiscalizacion.entity.ReglaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.SeveridadAlerta;
import com.tributario.grupo10.modules.fiscalizacion.service.AlertaInconsistenciaService;
import com.tributario.grupo10.modules.fiscalizacion.service.MotorReglasFiscalizacion;
import com.tributario.grupo10.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/fiscalizacion/alertas")
@RequiredArgsConstructor
public class AlertaController {

    private final AlertaInconsistenciaService alertaService;
    private final MotorReglasFiscalizacion motor;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<PageResponse<AlertaResponse>> listar(
        @RequestParam(required = false) ReglaInconsistencia regla,
        @RequestParam(required = false) SeveridadAlerta severidad,
        @RequestParam(required = false) EstadoAlerta estado,
        @RequestParam(required = false) Long contribuyenteId,
        Pageable pageable
    ) {
        return ResponseEntity.ok(alertaService.listar(regla, severidad, estado, contribuyenteId, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<AlertaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(alertaService.obtener(id));
    }

    @PostMapping("/detectar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<MotorResultadoResponse> detectar(@RequestParam(required = false) LocalDate hasta) {
        LocalDate fecha = hasta == null ? LocalDate.now() : hasta;
        return ResponseEntity.ok(motor.detectar(fecha));
    }

    @PostMapping("/{id}/descartar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<AlertaResponse> descartar(@PathVariable Long id,
                                                    @Valid @RequestBody(required = false) AlertaAccionRequest req) {
        return ResponseEntity.ok(alertaService.descartar(id, req));
    }

    @PostMapping("/{id}/en-revision")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<AlertaResponse> marcarEnRevision(@PathVariable Long id,
                                                           @Valid @RequestBody(required = false) AlertaAccionRequest req) {
        return ResponseEntity.ok(alertaService.marcarEnRevision(id, req));
    }
}
