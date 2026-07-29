package com.tributario.grupo10.modules.fiscalizacion.service;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.fiscalizacion.dto.request.HallazgoRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.request.OrdenCierreRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.request.OrdenEmisionRequest;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.HallazgoResponse;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.OrdenResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.AlertaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoOrdenVerificacion;
import com.tributario.grupo10.modules.fiscalizacion.entity.Hallazgo;
import com.tributario.grupo10.modules.fiscalizacion.entity.OrdenVerificacion;
import com.tributario.grupo10.modules.fiscalizacion.event.DeudaFiscalizacionDeterminadaEvent;
import com.tributario.grupo10.modules.fiscalizacion.mapper.FiscalizacionMapper;
import com.tributario.grupo10.modules.fiscalizacion.repository.HallazgoRepository;
import com.tributario.grupo10.modules.fiscalizacion.repository.OrdenVerificacionRepository;
import com.tributario.grupo10.modules.fiscalizacion.util.NumeroOrdenVerificacionGenerator;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenVerificacionService {

    private final OrdenVerificacionRepository ordenRepository;
    private final HallazgoRepository hallazgoRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ImpuestoRepository impuestoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlertaInconsistenciaService alertaService;
    private final FiscalizacionMapper mapper;
    private final NumeroOrdenVerificacionGenerator numeroGenerator;
    private final AuditoriaService auditoriaService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrdenResponse emitir(OrdenEmisionRequest req) {
        if (req.alcancePeriodoDesde() > req.alcancePeriodoHasta()) {
            throw new ReglaNegocioException("alcancePeriodoDesde debe ser <= alcancePeriodoHasta");
        }
        Usuario fiscalizador = usuarioRepository.findById(req.fiscalizadorId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", req.fiscalizadorId()));
        if (!"FISCALIZADOR".equals(fiscalizador.getRol().getCodigo())) {
            throw new ReglaNegocioException("El usuario asignado no tiene rol FISCALIZADOR");
        }
        Contribuyente contribuyente = contribuyenteRepository.findById(req.contribuyenteId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", req.contribuyenteId()));
        Impuesto impuesto = impuestoRepository.findById(req.alcanceImpuestoId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("Impuesto", req.alcanceImpuestoId()));

        AlertaInconsistencia alerta = null;
        if (req.alertaOrigenId() != null) {
            alerta = alertaService.obtenerEntidad(req.alertaOrigenId());
        }

        OrdenVerificacion o = new OrdenVerificacion();
        o.setNumero(numeroGenerator.siguiente());
        o.setFiscalizador(fiscalizador);
        o.setContribuyente(contribuyente);
        o.setAlcanceImpuesto(impuesto);
        o.setAlcanceAnio(req.alcanceAnio());
        o.setAlcancePeriodoDesde(req.alcancePeriodoDesde());
        o.setAlcancePeriodoHasta(req.alcancePeriodoHasta());
        o.setEstado(EstadoOrdenVerificacion.EMITIDA);
        o.setFechaEmision(LocalDateTime.now());
        o.setAlertaOrigen(alerta);
        OrdenVerificacion guardada = ordenRepository.save(o);

        if (alerta != null) {
            alertaService.marcarConvertida(alerta);
        }

        auditoriaService.registrar(AccionAuditoria.CREAR, "OrdenVerificacion", guardada.getId(),
            "Emitida %s fiscalizador=%d contribuyente=%d impuesto=%s".formatted(
                guardada.getNumero(), fiscalizador.getId(), contribuyente.getId(), impuesto.getCodigo()));

        return mapper.toOrdenResponse(guardada, List.of());
    }

    @Transactional(readOnly = true)
    public PageResponse<OrdenResponse> listar(EstadoOrdenVerificacion estado, Pageable pageable) {
        Long fiscalizadorId = null;
        if (SecurityUtils.ROL_FISCALIZADOR.equals(SecurityUtils.getCurrentRol())) {
            fiscalizadorId = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        }
        Page<OrdenResponse> page = ordenRepository.buscar(fiscalizadorId, estado, pageable)
            .map(o -> mapper.toOrdenResponse(o, hallazgoRepository.findByOrdenId(o.getId())));
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrdenResponse> misOrdenes(Pageable pageable) {
        Long fiscalizadorId = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        if (fiscalizadorId == null) {
            throw new AccesoDenegadoException("Usuario sin identidad");
        }
        Page<OrdenResponse> page = ordenRepository.findByFiscalizadorId(fiscalizadorId, pageable)
            .map(o -> mapper.toOrdenResponse(o, hallazgoRepository.findByOrdenId(o.getId())));
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtener(Long id) {
        OrdenVerificacion o = obtenerEntidad(id);
        verificarAsignacion(o);
        return mapper.toOrdenResponse(o, hallazgoRepository.findByOrdenId(id));
    }

    @Transactional
    public HallazgoResponse registrarHallazgo(Long ordenId, HallazgoRequest req) {
        OrdenVerificacion o = obtenerEntidad(ordenId);
        verificarAsignacion(o);
        if (o.getEstado() != EstadoOrdenVerificacion.EMITIDA && o.getEstado() != EstadoOrdenVerificacion.EN_REVISION) {
            throw new ConflictoRecursoException("La orden no admite nuevos hallazgos")
                .con("estadoActual", o.getEstado().name());
        }
        if (o.getEstado() == EstadoOrdenVerificacion.EMITIDA) {
            o.setEstado(EstadoOrdenVerificacion.EN_REVISION);
            ordenRepository.save(o);
        }
        Hallazgo h = new Hallazgo();
        h.setOrden(o);
        h.setTipoHallazgo(req.tipoHallazgo());
        h.setDescripcion(req.descripcion());
        h.setMontoSugerido(req.montoSugerido());
        h.setReferenciaDeclaracionId(req.referenciaDeclaracionId());
        h.setReferenciaFacturaId(req.referenciaFacturaId());
        Hallazgo guardado = hallazgoRepository.save(h);
        auditoriaService.registrar(AccionAuditoria.CREAR, "Hallazgo", guardado.getId(),
            "OV=%s tipo=%s monto=%s".formatted(o.getNumero(), req.tipoHallazgo().name(), req.montoSugerido()));
        return mapper.toHallazgoResponse(guardado);
    }

    @Transactional
    public OrdenResponse cerrar(Long ordenId, OrdenCierreRequest req) {
        OrdenVerificacion o = obtenerEntidad(ordenId);
        verificarAsignacion(o);
        if (o.getEstado() == EstadoOrdenVerificacion.CERRADA_CONFORME
            || o.getEstado() == EstadoOrdenVerificacion.CERRADA_CON_DEUDA) {
            throw new ConflictoRecursoException("La orden ya se encuentra cerrada")
                .con("estadoActual", o.getEstado().name());
        }
        List<Hallazgo> hallazgos = hallazgoRepository.findByOrdenId(ordenId);
        o.setConclusion(req.conclusion());
        o.setFechaCierre(LocalDateTime.now());
        if (Boolean.TRUE.equals(req.conforme())) {
            o.setEstado(EstadoOrdenVerificacion.CERRADA_CONFORME);
            o.setMontoDeterminado(BigDecimal.ZERO);
        } else {
            BigDecimal total = hallazgos.stream()
                .map(Hallazgo::getMontoSugerido)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            o.setEstado(EstadoOrdenVerificacion.CERRADA_CON_DEUDA);
            o.setMontoDeterminado(total);
        }
        OrdenVerificacion guardada = ordenRepository.save(o);

        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "OrdenVerificacion", ordenId,
            "%s monto=%s".formatted(guardada.getEstado().name(), guardada.getMontoDeterminado()));

        if (guardada.getEstado() == EstadoOrdenVerificacion.CERRADA_CON_DEUDA
            && guardada.getMontoDeterminado() != null
            && guardada.getMontoDeterminado().signum() > 0) {
            eventPublisher.publishEvent(new DeudaFiscalizacionDeterminadaEvent(
                guardada.getId(),
                guardada.getContribuyente().getId(),
                guardada.getAlcanceImpuesto().getId(),
                guardada.getAlcanceAnio(),
                guardada.getAlcancePeriodoDesde(),
                guardada.getAlcancePeriodoHasta(),
                guardada.getMontoDeterminado()
            ));
        }

        return mapper.toOrdenResponse(guardada, hallazgos);
    }

    public OrdenVerificacion obtenerEntidad(Long id) {
        return ordenRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("OrdenVerificacion", id));
    }

    private void verificarAsignacion(OrdenVerificacion o) {
        if (SecurityUtils.isAdministrador()) {
            return;
        }
        Long usuarioId = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        if (usuarioId == null || !usuarioId.equals(o.getFiscalizador().getId())) {
            throw new AccesoDenegadoException("La orden no esta asignada a este fiscalizador");
        }
    }
}
