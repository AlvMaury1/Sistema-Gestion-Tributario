package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.response.CatalogoItemResponse;
import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final RegimenTributarioRepository regimenRepository;
    private final CategoriaContribuyenteRepository categoriaRepository;
    private final TipoContribuyenteRepository tipoRepository;
    private final ActividadEconomicaRepository actividadRepository;

    @Transactional(readOnly = true)
    public List<CatalogoItemResponse> listarRegimenes() {
        return regimenRepository.findByActivoTrue().stream()
            .map(this::deRegimen)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogoItemResponse> listarCategorias() {
        return categoriaRepository.findAll().stream()
            .map(this::deCategoria)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogoItemResponse> listarTiposContribuyente() {
        return tipoRepository.findAll().stream()
            .map(this::deTipo)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogoItemResponse> listarActividadesEconomicas() {
        return actividadRepository.findByActivoTrue().stream()
            .map(this::deActividad)
            .toList();
    }

    private CatalogoItemResponse deRegimen(RegimenTributario r) {
        return new CatalogoItemResponse(r.getId(), r.getCodigo(), r.getNombre());
    }

    private CatalogoItemResponse deCategoria(CategoriaContribuyente c) {
        return new CatalogoItemResponse(c.getId(), c.getCodigo(), c.getNombre());
    }

    private CatalogoItemResponse deTipo(TipoContribuyente t) {
        return new CatalogoItemResponse(t.getId(), t.getCodigo(), t.getNombre());
    }

    private CatalogoItemResponse deActividad(ActividadEconomica a) {
        return new CatalogoItemResponse(a.getId(), a.getCodigo(), a.getDescripcion());
    }
}
