package com.tributario.grupo10.modules.facturacion.controller;

import com.tributario.grupo10.modules.facturacion.dto.request.AnularFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.request.EmitirFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResumenResponse;
import com.tributario.grupo10.modules.facturacion.service.FacturaService;
import com.tributario.grupo10.modules.facturacion.util.QrGeneratorService;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class FacturaController {

    private final FacturaService facturaService;
    private final QrGeneratorService qrGeneratorService;

    @PostMapping
    public ResponseEntity<FacturaResponse> emitir(
        @RequestParam(required = false) Long contribuyenteId,
        @Valid @RequestBody EmitirFacturaRequest request
    ) {
        Long id = resolverContribuyenteId(contribuyenteId);
        FacturaResponse resp = facturaService.emitir(id, request);
        return ResponseEntity.created(URI.create("/api/facturas/" + resp.id())).body(resp);
    }

    @GetMapping
    public ResponseEntity<PageResponse<FacturaResumenResponse>> listar(
        @RequestParam(required = false) Long contribuyenteId,
        @RequestParam(required = false) Short anio,
        @RequestParam(required = false) Short mes,
        Pageable pageable
    ) {
        Long id = resolverContribuyenteId(contribuyenteId);
        return ResponseEntity.ok(facturaService.listar(id, anio, mes, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacturaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(facturaService.obtener(id));
    }

    @PostMapping("/{id}/anular")
    public ResponseEntity<FacturaResponse> anular(
        @PathVariable Long id,
        @Valid @RequestBody AnularFacturaRequest request
    ) {
        return ResponseEntity.ok(facturaService.anular(id, request));
    }

    @GetMapping(value = "/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable Long id) {
        FacturaResponse f = facturaService.obtener(id);
        byte[] png = qrGeneratorService.generarPng(f.qrUrl());
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    private Long resolverContribuyenteId(Long solicitado) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null) {
                throw new AccesoDenegadoException("Usuario CONTRIBUYENTE sin contribuyente asociado");
            }
            return propio;
        }
        if (solicitado == null) {
            throw new AccesoDenegadoException("El administrador debe indicar contribuyenteId");
        }
        return solicitado;
    }
}
