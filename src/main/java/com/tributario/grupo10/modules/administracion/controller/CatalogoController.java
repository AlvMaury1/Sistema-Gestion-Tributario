package com.tributario.grupo10.modules.administracion.controller;

import com.tributario.grupo10.modules.administracion.dto.response.CatalogoItemResponse;
import com.tributario.grupo10.modules.administracion.service.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @GetMapping("/regimenes")
    public ResponseEntity<List<CatalogoItemResponse>> regimenes() {
        return ResponseEntity.ok(catalogoService.listarRegimenes());
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CatalogoItemResponse>> categorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }

    @GetMapping("/tipos-contribuyente")
    public ResponseEntity<List<CatalogoItemResponse>> tiposContribuyente() {
        return ResponseEntity.ok(catalogoService.listarTiposContribuyente());
    }

    @GetMapping("/actividades-economicas")
    public ResponseEntity<List<CatalogoItemResponse>> actividadesEconomicas() {
        return ResponseEntity.ok(catalogoService.listarActividadesEconomicas());
    }
}
