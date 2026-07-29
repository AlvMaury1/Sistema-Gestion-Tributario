package com.tributario.grupo10.modules.facturacion.controller;

import com.tributario.grupo10.modules.facturacion.dto.response.VerificacionFacturaPublicaResponse;
import com.tributario.grupo10.modules.facturacion.service.VerificacionPublicaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/verificar-factura")
@RequiredArgsConstructor
public class PublicFacturaController {

    private final VerificacionPublicaService verificacionPublicaService;

    @GetMapping("/{cuf}")
    public ResponseEntity<VerificacionFacturaPublicaResponse> verificar(@PathVariable String cuf) {
        return ResponseEntity.ok(verificacionPublicaService.verificarPorCuf(cuf));
    }
}
