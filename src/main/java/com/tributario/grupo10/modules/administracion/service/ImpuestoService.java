package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.ActualizarImpuestoRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CrearImpuestoRequest;
import com.tributario.grupo10.modules.administracion.dto.response.ImpuestoResponse;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.mapper.ImpuestoMapper;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ImpuestoService {

    private final ImpuestoRepository impuestoRepository;
    private final ImpuestoMapper impuestoMapper;

    @Transactional
    public ImpuestoResponse crear(CrearImpuestoRequest request) {
        if (impuestoRepository.existsByCodigo(request.codigo())) {
            throw new ConflictoRecursoException("Impuesto ya registrado").con("codigo", request.codigo());
        }
        Impuesto imp = new Impuesto();
        imp.setCodigo(request.codigo());
        imp.setNombre(request.nombre());
        imp.setFormulario(request.formulario());
        imp.setPeriodicidad(request.periodicidad());
        imp.setActivo(true);
        return impuestoMapper.toResponse(impuestoRepository.save(imp));
    }

    @Transactional
    public ImpuestoResponse actualizar(Long id, ActualizarImpuestoRequest request) {
        Impuesto imp = obtenerEntidad(id);
        imp.setNombre(request.nombre());
        imp.setFormulario(request.formulario());
        imp.setActivo(request.activo());
        return impuestoMapper.toResponse(impuestoRepository.save(imp));
    }

    @Transactional(readOnly = true)
    public ImpuestoResponse obtener(Long id) {
        return impuestoMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional(readOnly = true)
    public List<ImpuestoResponse> listar() {
        return impuestoMapper.toResponseList(impuestoRepository.findAll());
    }

    public Impuesto obtenerEntidad(Long id) {
        return impuestoRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Impuesto", id));
    }
}
