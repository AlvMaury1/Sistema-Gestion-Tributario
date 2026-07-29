package com.tributario.grupo10.modules.pago.controller;

import com.tributario.grupo10.modules.pago.dto.response.BoletaResponse;
import com.tributario.grupo10.modules.pago.dto.response.BoletaSummary;
import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.TipoBoleta;
import com.tributario.grupo10.modules.pago.service.BoletaPagoService;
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
@RequestMapping("/api/boletas")
@RequiredArgsConstructor
public class BoletaPagoController {

    private final BoletaPagoService boletaPagoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR')")
    public ResponseEntity<PageResponse<BoletaSummary>> listar(
        @RequestParam(required = false) EstadoBoleta estado,
        @RequestParam(required = false) TipoBoleta tipo,
        @RequestParam(required = false) Long contribuyenteId,
        Pageable pageable
    ) {
        return ResponseEntity.ok(boletaPagoService.listarTodas(estado, tipo, contribuyenteId, pageable));
    }

    @GetMapping("/mis")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public ResponseEntity<PageResponse<BoletaSummary>> listarMisBoletas(Pageable pageable) {
        return ResponseEntity.ok(boletaPagoService.listarMisBoletas(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','FISCALIZADOR','CONTRIBUYENTE')")
    public ResponseEntity<BoletaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(boletaPagoService.obtener(id));
    }
}
