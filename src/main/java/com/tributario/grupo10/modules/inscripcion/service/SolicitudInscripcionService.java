package com.tributario.grupo10.modules.inscripcion.service;

import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudCreateRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudDocumentoRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudObservacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudRechazoRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.NitSugeridoResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudSummary;
import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudDocumento;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import com.tributario.grupo10.modules.inscripcion.mapper.SolicitudMapper;
import com.tributario.grupo10.modules.inscripcion.repository.SolicitudInscripcionRepository;
import com.tributario.grupo10.modules.inscripcion.util.NitGenerator;
import com.tributario.grupo10.modules.inscripcion.util.NumeroTramiteGenerator;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.enums.TipoPersona;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import com.tributario.grupo10.shared.exception.SolicitudEstadoInvalidoException;
import com.tributario.grupo10.shared.exception.SolicitudNoEncontradaException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SolicitudInscripcionService {

    private final SolicitudInscripcionRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final NumeroTramiteGenerator numeroTramiteGenerator;
    private final SolicitudMapper solicitudMapper;
    private final AuditoriaService auditoriaService;

    // ─── Escrituras ────────────────────────────────────────────────

    @Transactional
    public SolicitudResponse crear(SolicitudCreateRequest req) {
        validarCoherenciaTipoPersona(req);

        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setNumeroTramite(numeroTramiteGenerator.siguiente());
        s.setTipoPersona(req.tipoPersona());
        s.setTipoDocumento(req.tipoDocumento());
        s.setNumeroDocumento(req.numeroDocumento() != null ? req.numeroDocumento().trim() : null);
        s.setComplementoCi(req.complementoCi() != null && !req.complementoCi().isBlank()
            ? req.complementoCi().trim().toUpperCase()
            : null);
        s.setRazonSocial(req.razonSocial());
        s.setNombres(req.nombres());
        s.setApellidoPaterno(req.apellidoPaterno());
        s.setApellidoMaterno(req.apellidoMaterno());
        s.setDenominacion(calcularDenominacion(req));
        s.setDomicilioFiscal(req.domicilioFiscal());
        s.setEmail(req.email());
        s.setTelefono(req.telefono());
        s.setFechaInicioActividades(req.fechaInicioActividades());
        s.setEstado(EstadoSolicitud.PENDIENTE);
        s.setFechaEnvio(LocalDateTime.now());

        if (req.documentos() != null) {
            for (SolicitudDocumentoRequest dr : req.documentos()) {
                SolicitudDocumento sd = new SolicitudDocumento();
                sd.setTipo(dr.tipo());
                sd.setNombreArchivo(dr.nombreArchivo());
                sd.setFechaCarga(LocalDateTime.now());
                s.agregarDocumento(sd);
            }
        }

        SolicitudInscripcion guardada = solicitudRepository.save(s);

        auditoriaService.registrar(
            AccionAuditoria.CREAR,
            "SolicitudInscripcion",
            guardada.getId(),
            "Solicitud publica de inscripcion enviada: tramite=%s email=%s".formatted(
                guardada.getNumeroTramite(), guardada.getEmail())
        );

        return solicitudMapper.toResponse(guardada);
    }

    @Transactional
    public SolicitudResponse observar(Long id, SolicitudObservacionRequest req) {
        SolicitudInscripcion s = obtenerEntidad(id);
        exigirEstado(s, EstadoSolicitud.PENDIENTE, "OBSERVAR");
        s.setEstado(EstadoSolicitud.OBSERVADA);
        s.setObservaciones(req.observaciones());
        s.setFechaResolucion(LocalDateTime.now());
        s.setResueltoPor(usuarioActual());

        auditoriaService.registrar(
            AccionAuditoria.CAMBIO_ESTADO,
            "SolicitudInscripcion",
            s.getId(),
            "OBSERVADA: %s".formatted(req.observaciones())
        );

        return solicitudMapper.toResponse(solicitudRepository.save(s));
    }

    @Transactional
    public SolicitudResponse rechazar(Long id, SolicitudRechazoRequest req) {
        SolicitudInscripcion s = obtenerEntidad(id);
        if (s.getEstado() == EstadoSolicitud.APROBADA || s.getEstado() == EstadoSolicitud.RECHAZADA) {
            throw new SolicitudEstadoInvalidoException(
                "La solicitud ya esta resuelta y no puede ser rechazada",
                s.getEstado().name(),
                "PENDIENTE u OBSERVADA"
            );
        }
        s.setEstado(EstadoSolicitud.RECHAZADA);
        s.setObservaciones(req.motivo());
        s.setFechaResolucion(LocalDateTime.now());
        s.setResueltoPor(usuarioActual());

        auditoriaService.registrar(
            AccionAuditoria.CAMBIO_ESTADO,
            "SolicitudInscripcion",
            s.getId(),
            "RECHAZADA: %s".formatted(req.motivo())
        );

        return solicitudMapper.toResponse(solicitudRepository.save(s));
    }

    // ─── Consultas ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public SolicitudResponse consultarPorNumeroTramite(String numeroTramite) {
        SolicitudInscripcion s = solicitudRepository.findByNumeroTramite(numeroTramite)
            .orElseThrow(() -> SolicitudNoEncontradaException.porNumeroTramite(numeroTramite));
        return solicitudMapper.toResponse(s);
    }

    @Transactional(readOnly = true)
    public SolicitudResponse obtener(Long id) {
        return solicitudMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional(readOnly = true)
    public NitSugeridoResponse sugerirNit(Long solicitudId) {
        SolicitudInscripcion s = obtenerEntidad(solicitudId);
        if (s.getEstado() != EstadoSolicitud.PENDIENTE && s.getEstado() != EstadoSolicitud.OBSERVADA) {
            throw new SolicitudEstadoInvalidoException(
                "Solo se sugiere NIT para solicitudes en estado PENDIENTE u OBSERVADA",
                s.getEstado().name(),
                "PENDIENTE u OBSERVADA"
            );
        }
        if (s.getNumeroDocumento() == null || s.getNumeroDocumento().isBlank()) {
            throw new ReglaNegocioException(
                "La solicitud no registra numero de documento, ingrese el NIT manualmente"
            );
        }
        String nitSugerido = NitGenerator.sugerirNit(
            s.getNumeroDocumento(), s.getTipoPersona(), contribuyenteRepository
        );
        return new NitSugeridoResponse(
            nitSugerido,
            s.getNumeroDocumento(),
            NitGenerator.prefijoParaTipoPersona(s.getTipoPersona())
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<SolicitudSummary> listar(EstadoSolicitud estado, String nit, Pageable pageable) {
        Page<SolicitudInscripcion> page;
        boolean hayEstado = estado != null;
        boolean hayNit = nit != null && !nit.isBlank();
        String nitTrim = hayNit ? nit.trim() : null;

        if (hayEstado && hayNit) {
            page = solicitudRepository.findByEstadoAndNitSolicitadoContaining(estado, nitTrim, pageable);
        } else if (hayEstado) {
            page = solicitudRepository.findByEstado(estado, pageable);
        } else if (hayNit) {
            page = solicitudRepository.findByNitSolicitadoContaining(nitTrim, pageable);
        } else {
            page = solicitudRepository.findAll(pageable);
        }
        return PageResponse.desde(page.map(solicitudMapper::toSummary));
    }

    // ─── Helpers ───────────────────────────────────────────────────

    public SolicitudInscripcion obtenerEntidad(Long id) {
        SolicitudInscripcion s = solicitudRepository.findById(id)
            .orElseThrow(() -> SolicitudNoEncontradaException.porId(id));
        if (s.isDeleted()) {
            throw SolicitudNoEncontradaException.porId(id);
        }
        return s;
    }

    public void exigirEstado(SolicitudInscripcion s, EstadoSolicitud requerido, String operacion) {
        if (s.getEstado() != requerido) {
            throw new SolicitudEstadoInvalidoException(
                "No se puede %s una solicitud en estado %s".formatted(operacion, s.getEstado()),
                s.getEstado().name(),
                requerido.name()
            );
        }
    }

    private void validarCoherenciaTipoPersona(SolicitudCreateRequest req) {
        if (req.tipoPersona() == TipoPersona.NATURAL) {
            if (req.nombres() == null || req.nombres().isBlank()
                || req.apellidoPaterno() == null || req.apellidoPaterno().isBlank()) {
                throw new ReglaNegocioException("Persona natural requiere nombres y apellido paterno");
            }
        } else {
            if (req.razonSocial() == null || req.razonSocial().isBlank()) {
                throw new ReglaNegocioException("Persona juridica o empresa unipersonal requiere razon social");
            }
        }
    }

    private String calcularDenominacion(SolicitudCreateRequest req) {
        if (req.tipoPersona() == TipoPersona.NATURAL) {
            StringBuilder sb = new StringBuilder();
            if (req.nombres() != null) sb.append(req.nombres().trim());
            if (req.apellidoPaterno() != null) sb.append(' ').append(req.apellidoPaterno().trim());
            if (req.apellidoMaterno() != null && !req.apellidoMaterno().isBlank()) {
                sb.append(' ').append(req.apellidoMaterno().trim());
            }
            return sb.toString().trim();
        }
        return req.razonSocial();
    }

    private Usuario usuarioActual() {
        Long id = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        if (id == null) return null;
        return usuarioRepository.findById(id).orElse(null);
    }
}
