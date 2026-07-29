package com.tributario.grupo10.shared.audit;

import com.tributario.grupo10.shared.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit-log")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AuditoriaController {

    private final AuditoriaRepository auditoriaRepository;

    @GetMapping
    public ResponseEntity<PageResponse<AuditoriaResponse>> listar(
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String entidad,
        @RequestParam(required = false) AccionAuditoria accion,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
        Pageable pageable
    ) {
        Page<AuditoriaResponse> page = auditoriaRepository
            .buscar(username, entidad, accion, desde, hasta, pageable)
            .map(AuditoriaResponse::desde);
        return ResponseEntity.ok(PageResponse.desde(page));
    }
}
