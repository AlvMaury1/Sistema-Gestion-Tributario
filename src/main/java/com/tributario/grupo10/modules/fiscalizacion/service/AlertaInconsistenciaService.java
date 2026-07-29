package com.tributario.grupo10.modules.fiscalizacion.service;

import com.tributario.grupo10.modules.fiscalizacion.dto.request.AlertaAccionRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.AlertaResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.AlertaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoAlerta;
import com.tributario.grupo10.modules.fiscalizacion.entity.ReglaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.SeveridadAlerta;
import com.tributario.grupo10.modules.fiscalizacion.mapper.FiscalizacionMapper;
import com.tributario.grupo10.modules.fiscalizacion.repository.AlertaInconsistenciaRepository;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertaInconsistenciaService {

    private final AlertaInconsistenciaRepository alertaRepository;
    private final FiscalizacionMapper mapper;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public PageResponse<AlertaResponse> listar(ReglaInconsistencia regla, SeveridadAlerta severidad,
                                               EstadoAlerta estado, Long contribuyenteId, Pageable pageable) {
        Page<AlertaResponse> page = alertaRepository
            .buscar(regla, severidad, estado, contribuyenteId, pageable)
            .map(mapper::toAlertaResponse);
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public AlertaResponse obtener(Long id) {
        return mapper.toAlertaResponse(obtenerEntidad(id));
    }

    @Transactional
    public AlertaResponse descartar(Long id, AlertaAccionRequest req) {
        AlertaInconsistencia a = obtenerEntidad(id);
        if (a.getEstado() == EstadoAlerta.CONVERTIDA || a.getEstado() == EstadoAlerta.DESCARTADA) {
            throw new ConflictoRecursoException("La alerta no puede descartarse en su estado actual")
                .con("estadoActual", a.getEstado().name());
        }
        a.setEstado(EstadoAlerta.DESCARTADA);
        a.setNotas(req == null ? null : req.notas());
        AlertaInconsistencia guardada = alertaRepository.save(a);
        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "AlertaInconsistencia", id,
            "DESCARTADA notas=%s".formatted(req == null ? "" : req.notas()));
        return mapper.toAlertaResponse(guardada);
    }

    @Transactional
    public AlertaResponse marcarEnRevision(Long id, AlertaAccionRequest req) {
        AlertaInconsistencia a = obtenerEntidad(id);
        if (a.getEstado() != EstadoAlerta.ABIERTA) {
            throw new ConflictoRecursoException("Solo alertas ABIERTAS pueden pasar a revision")
                .con("estadoActual", a.getEstado().name());
        }
        a.setEstado(EstadoAlerta.EN_REVISION);
        a.setNotas(req == null ? null : req.notas());
        AlertaInconsistencia guardada = alertaRepository.save(a);
        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "AlertaInconsistencia", id,
            "EN_REVISION notas=%s".formatted(req == null ? "" : req.notas()));
        return mapper.toAlertaResponse(guardada);
    }

    public AlertaInconsistencia obtenerEntidad(Long id) {
        return alertaRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("AlertaInconsistencia", id));
    }

    @Transactional
    public void marcarConvertida(AlertaInconsistencia alerta) {
        alerta.setEstado(EstadoAlerta.CONVERTIDA);
        alertaRepository.save(alerta);
    }
}
