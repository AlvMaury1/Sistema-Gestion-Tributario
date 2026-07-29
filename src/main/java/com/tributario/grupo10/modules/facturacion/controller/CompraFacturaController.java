package com.tributario.grupo10.modules.facturacion.controller;

import com.tributario.grupo10.modules.facturacion.dto.request.RegistrarCompraFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.CompraFacturaResponse;
import com.tributario.grupo10.modules.facturacion.service.CompraFacturaService;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR','CONTRIBUYENTE')")
public class CompraFacturaController {

    private final CompraFacturaService compraFacturaService;

    @PostMapping
    public ResponseEntity<CompraFacturaResponse> registrar(
        @RequestParam(required = false) Long contribuyenteId,
        @Valid @RequestBody RegistrarCompraFacturaRequest request
    ) {
        Long id = resolverContribuyenteId(contribuyenteId);
        CompraFacturaResponse resp = compraFacturaService.registrar(id, request);
        return ResponseEntity.created(URI.create("/api/compras/" + resp.id())).body(resp);
    }

    @GetMapping
    public ResponseEntity<PageResponse<CompraFacturaResponse>> listar(
        @RequestParam(required = false) Long contribuyenteId,
        @RequestParam(required = false) Short anio,
        @RequestParam(required = false) Short mes,
        Pageable pageable
    ) {
        Long id = resolverContribuyenteId(contribuyenteId);
        return ResponseEntity.ok(compraFacturaService.listar(id, anio, mes, pageable));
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
