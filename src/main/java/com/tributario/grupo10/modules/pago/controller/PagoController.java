package com.tributario.grupo10.modules.pago.controller;

import com.tributario.grupo10.modules.pago.dto.request.PagoRequest;
import com.tributario.grupo10.modules.pago.dto.response.PagoResponse;
import com.tributario.grupo10.modules.pago.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping("/boletas/{boletaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
    public ResponseEntity<PagoResponse> pagar(@PathVariable Long boletaId,
                                              @Valid @RequestBody PagoRequest request) {
        return ResponseEntity.ok(pagoService.pagar(boletaId, request));
    }
}
