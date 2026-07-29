package com.tributario.grupo10.modules.declaracion.service;

import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResumenResponse;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.mapper.DeclaracionMapper;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleCompraRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleVentaRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeclaracionQueryService {

    private final DeclaracionRepository declaracionRepository;
    private final DeclaracionDetalleVentaRepository ventaRepository;
    private final DeclaracionDetalleCompraRepository compraRepository;
    private final DeclaracionMapper declaracionMapper;
    private final DeclaracionAccessHelper accessHelper;

    @Transactional(readOnly = true)
    public DeclaracionResponse obtener(Long id) {
        Declaracion d = declaracionRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Declaracion", id));
        accessHelper.verificarPropiedad(d.getContribuyente().getId());
        return declaracionMapper.toResponse(
            d,
            ventaRepository.findByDeclaracionId(id),
            compraRepository.findByDeclaracionId(id)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<DeclaracionResumenResponse> listar(Long contribuyenteId, TipoDeclaracion tipo, Pageable pageable) {
        Long id = accessHelper.resolverContribuyenteId(contribuyenteId);
        Page<Declaracion> page = tipo != null
            ? declaracionRepository.findByContribuyenteIdAndTipo(id, tipo, pageable)
            : declaracionRepository.findByContribuyenteId(id, pageable);
        return PageResponse.desde(page.map(declaracionMapper::toResumen));
    }
}
