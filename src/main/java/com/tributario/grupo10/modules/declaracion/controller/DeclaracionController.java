package com.tributario.grupo10.modules.declaracion.controller;

import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResumenResponse;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.service.DeclaracionQueryService;
import com.tributario.grupo10.shared.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/declaraciones")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class DeclaracionController {

    private final DeclaracionQueryService declaracionQueryService;

    @GetMapping
    public ResponseEntity<PageResponse<DeclaracionResumenResponse>> listar(
        @RequestParam(required = false) Long contribuyenteId,
        @RequestParam(required = false) TipoDeclaracion tipo,
        Pageable pageable
    ) {
        return ResponseEntity.ok(declaracionQueryService.listar(contribuyenteId, tipo, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeclaracionResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(declaracionQueryService.obtener(id));
    }
}
