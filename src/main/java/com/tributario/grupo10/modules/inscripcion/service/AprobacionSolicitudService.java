package com.tributario.grupo10.modules.inscripcion.service;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.Rol;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.RolRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.ContribuyenteActividad;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteActividadRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.modules.contribuyente.service.PeriodoObligacionService;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudActividadRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudAprobacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.AprobacionResponse;
import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudActividad;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import com.tributario.grupo10.modules.inscripcion.repository.SolicitudInscripcionRepository;
import com.tributario.grupo10.modules.inscripcion.util.PasswordGenerator;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.enums.CategoriaFiscal;
import com.tributario.grupo10.shared.enums.EstadoNit;
import com.tributario.grupo10.shared.enums.TipoPersona;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Aprobacion transaccional de una solicitud de inscripcion. En un unico commit crea:
 *   1) el Contribuyente
 *   2) las relaciones ContribuyenteActividad (N:M con la actividad principal)
 *   3) el Usuario con rol CONTRIBUYENTE y password temporal generada
 *   4) las Obligaciones tributarias iniciales segun regimen (IVA/IT/IUE si general)
 *   5) los PeriodoObligacion iniciales via PeriodoObligacionService
 *   6) marca la solicitud como APROBADA con auditoria
 * Si algo falla, todo se revierte gracias al @Transactional en este metodo (regla arq. 5).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AprobacionSolicitudService {

    private static final List<String> IMPUESTOS_REGIMEN_GENERAL = List.of("IVA", "IT", "IUE");

    private final SolicitudInscripcionRepository solicitudRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ContribuyenteActividadRepository contribuyenteActividadRepository;
    private final ObligacionRepository obligacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final TipoContribuyenteRepository tipoContribuyenteRepository;
    private final ImpuestoRepository impuestoRepository;
    private final RegimenTributarioRepository regimenRepository;
    private final CategoriaContribuyenteRepository categoriaRepository;
    private final ActividadEconomicaRepository actividadRepository;
    private final PeriodoObligacionService periodoObligacionService;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGenerator passwordGenerator;
    private final AuditoriaService auditoriaService;
    private final SolicitudInscripcionService solicitudInscripcionService;

    @Transactional
    public AprobacionResponse aprobar(Long solicitudId, SolicitudAprobacionRequest req) {
        SolicitudInscripcion solicitud = solicitudInscripcionService.obtenerEntidad(solicitudId);
        solicitudInscripcionService.exigirEstado(solicitud, EstadoSolicitud.PENDIENTE, "APROBAR");

        validarActividadPrincipalUnica(req.actividades());

        String nitAsignado = req.nitAsignado().trim();
        contribuyenteRepository.findByNit(nitAsignado).ifPresent(existente -> {
            throw new ConflictoRecursoException(
                "El NIT ya esta registrado en el padron"
            ).con("nit", nitAsignado)
             .con("contribuyenteId", existente.getId());
        });

        RegimenTributario regimen = regimenRepository.findById(req.regimenId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("RegimenTributario", req.regimenId()));
        CategoriaContribuyente categoria = categoriaRepository.findById(req.categoriaId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("CategoriaContribuyente", req.categoriaId()));

        String username = elegirUsername(req, nitAsignado);
        if (usuarioRepository.existsByUsername(username)) {
            throw new ConflictoRecursoException(
                "Ya existe un usuario con ese nombre"
            ).con("username", username);
        }

        Rol rolContribuyente = rolRepository.findByCodigo("CONTRIBUYENTE")
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "Rol CONTRIBUYENTE no esta configurado en el sistema"));

        TipoContribuyente tipoContribuyente = resolverTipoContribuyente(solicitud.getTipoPersona());

        List<ActividadResuelta> actividadesResueltas = new ArrayList<>();
        ActividadResuelta principal = null;
        for (SolicitudActividadRequest ar : req.actividades()) {
            ActividadEconomica actividad = actividadRepository.findById(ar.actividadEconomicaId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("ActividadEconomica", ar.actividadEconomicaId()));
            if (!actividad.isActivo()) {
                throw new ReglaNegocioException("La actividad economica %s no esta activa".formatted(actividad.getCodigo()));
            }
            ActividadResuelta resuelta = new ActividadResuelta(actividad, ar.esPrincipal());
            actividadesResueltas.add(resuelta);
            if (ar.esPrincipal()) principal = resuelta;
        }

        Contribuyente c = new Contribuyente();
        c.setNit(nitAsignado);
        c.setTipoContribuyente(tipoContribuyente);
        c.setDenominacion(solicitud.getDenominacion());
        c.setRazonSocial(solicitud.getRazonSocial());
        c.setNombres(solicitud.getNombres());
        c.setApellidoPaterno(solicitud.getApellidoPaterno());
        c.setApellidoMaterno(solicitud.getApellidoMaterno());
        c.setDomicilioFiscal(solicitud.getDomicilioFiscal());
        c.setActividadEconomica(principal.actividad());
        c.setRegimen(regimen);
        c.setCategoria(categoria);
        c.setEmail(solicitud.getEmail());
        c.setTelefono(solicitud.getTelefono());
        c.setFechaInicioActividades(solicitud.getFechaInicioActividades());
        c.setEstado(EstadoContribuyente.ACTIVO);
        c.setFechaEfectoEstado(LocalDate.now());
        c.setTipoPersona(solicitud.getTipoPersona());
        c.setCategoriaFiscal(mapearCategoriaFiscal(categoria.getCodigo()));
        c.setEstadoNit(EstadoNit.ACTIVO);
        c.setCierreGestion(req.cierreGestion());
        c.setGerenciaDistrital(req.gerenciaDistrital());
        Contribuyente contribuyenteGuardado = contribuyenteRepository.save(c);

        for (ActividadResuelta ar : actividadesResueltas) {
            ContribuyenteActividad ca = new ContribuyenteActividad();
            ca.setContribuyente(contribuyenteGuardado);
            ca.setActividad(ar.actividad());
            ca.setEsPrincipal(ar.esPrincipal());
            contribuyenteActividadRepository.save(ca);
        }

        String passwordTemporal = passwordGenerator.generar();
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(passwordTemporal));
        u.setEmail(solicitud.getEmail());
        u.setNombreCompleto(solicitud.getDenominacion());
        u.setRol(rolContribuyente);
        u.setContribuyente(contribuyenteGuardado);
        u.setActivo(true);
        u.setIntentosFallidos((short) 0);
        Usuario usuarioGuardado = usuarioRepository.save(u);

        List<Long> obligacionesIds = new ArrayList<>();
        if (!regimen.isEspecial()) {
            for (String codigoImpuesto : IMPUESTOS_REGIMEN_GENERAL) {
                Optional<Impuesto> impOpt = impuestoRepository.findByCodigo(codigoImpuesto);
                if (impOpt.isEmpty() || !impOpt.get().isActivo()) {
                    log.warn("Impuesto {} no configurado o inactivo, se omite en la aprobacion", codigoImpuesto);
                    continue;
                }
                Obligacion o = new Obligacion();
                o.setContribuyente(contribuyenteGuardado);
                o.setImpuesto(impOpt.get());
                o.setFechaInicio(solicitud.getFechaInicioActividades());
                Obligacion obligacionGuardada = obligacionRepository.save(o);
                periodoObligacionService.generarPeriodosExigibles(obligacionGuardada);
                obligacionesIds.add(obligacionGuardada.getId());
            }
        }

        solicitud.setNitSolicitado(nitAsignado);
        solicitud.setRegimen(regimen);
        solicitud.setCategoria(categoria);
        solicitud.setCierreGestion(req.cierreGestion());
        solicitud.setGerenciaDistrital(req.gerenciaDistrital());
        for (ActividadResuelta ar : actividadesResueltas) {
            SolicitudActividad sa = new SolicitudActividad();
            sa.setActividad(ar.actividad());
            sa.setEsPrincipal(ar.esPrincipal());
            solicitud.agregarActividad(sa);
        }
        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setFechaResolucion(LocalDateTime.now());
        solicitud.setResueltoPor(usuarioActual());
        solicitud.setContribuyenteGenerado(contribuyenteGuardado);
        solicitud.setUsuarioGenerado(usuarioGuardado);
        SolicitudInscripcion solicitudFinal = solicitudRepository.save(solicitud);

        auditoriaService.registrar(
            AccionAuditoria.CAMBIO_ESTADO,
            "SolicitudInscripcion",
            solicitudFinal.getId(),
            "APROBADA - contribuyenteId=%d usuarioId=%d obligaciones=%s".formatted(
                contribuyenteGuardado.getId(), usuarioGuardado.getId(), obligacionesIds)
        );
        auditoriaService.registrar(
            AccionAuditoria.CREAR,
            "Contribuyente",
            contribuyenteGuardado.getId(),
            "Alta via aprobacion de solicitud %s".formatted(solicitudFinal.getNumeroTramite())
        );
        auditoriaService.registrar(
            AccionAuditoria.CREAR,
            "Usuario",
            usuarioGuardado.getId(),
            "Alta de usuario CONTRIBUYENTE via aprobacion de solicitud %s".formatted(solicitudFinal.getNumeroTramite())
        );

        return new AprobacionResponse(
            solicitudFinal.getId(),
            solicitudFinal.getNumeroTramite(),
            contribuyenteGuardado.getId(),
            contribuyenteGuardado.getNit(),
            contribuyenteGuardado.getDenominacion(),
            usuarioGuardado.getId(),
            usuarioGuardado.getUsername(),
            passwordTemporal,
            obligacionesIds
        );
    }

    // ─── Helpers ───────────────────────────────────────────────────

    private String elegirUsername(SolicitudAprobacionRequest req, String nitAsignado) {
        if (req != null && req.usernameSugerido() != null && !req.usernameSugerido().isBlank()) {
            return req.usernameSugerido().trim();
        }
        return nitAsignado;
    }

    private void validarActividadPrincipalUnica(List<SolicitudActividadRequest> actividades) {
        long principales = actividades.stream().filter(SolicitudActividadRequest::esPrincipal).count();
        if (principales == 0) {
            throw new ReglaNegocioException("Debe marcar exactamente una actividad como principal");
        }
        if (principales > 1) {
            throw new ReglaNegocioException("Solo una actividad puede estar marcada como principal");
        }
    }

    private record ActividadResuelta(ActividadEconomica actividad, boolean esPrincipal) {}

    private TipoContribuyente resolverTipoContribuyente(TipoPersona tp) {
        String codigo = switch (tp) {
            case NATURAL -> "PERSONA_NATURAL";
            case JURIDICA -> "PERSONA_JURIDICA";
            case EMPRESA_UNIPERSONAL -> "EMPRESA_UNIPERSONAL";
        };
        return tipoContribuyenteRepository.findByCodigo(codigo)
            .orElseThrow(() -> RecursoNoEncontradoException.de("TipoContribuyente", codigo));
    }

    private CategoriaFiscal mapearCategoriaFiscal(String codigoCategoria) {
        return switch (codigoCategoria) {
            case "PRICO" -> CategoriaFiscal.PRICO;
            case "GRACO" -> CategoriaFiscal.GRACO;
            case "RESTO" -> CategoriaFiscal.RESTO_B;
            default -> CategoriaFiscal.RESTO_B;
        };
    }

    private Usuario usuarioActual() {
        Long id = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        if (id == null) return null;
        return usuarioRepository.findById(id).orElse(null);
    }
}
