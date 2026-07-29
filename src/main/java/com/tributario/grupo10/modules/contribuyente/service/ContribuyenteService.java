package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.dto.request.ActualizarContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CambiarRegimenRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CrearContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResumenResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.ObligacionResumenResponse;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.mapper.ContribuyenteMapper;
import com.tributario.grupo10.modules.contribuyente.mapper.ObligacionMapper;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteSpecifications;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ContribuyenteService {

    private static final Set<String> IMPUESTOS_NO_PERMITIDOS_EN_REGIMEN_ESPECIAL = Set.of("IVA", "IT", "IUE");
    private static final String PERSONA_NATURAL = "PERSONA_NATURAL";
    private static final String PERSONA_JURIDICA = "PERSONA_JURIDICA";
    private static final String EMPRESA_UNIPERSONAL = "EMPRESA_UNIPERSONAL";

    private final ContribuyenteRepository contribuyenteRepository;
    private final TipoContribuyenteRepository tipoRepository;
    private final ActividadEconomicaRepository actividadRepository;
    private final RegimenTributarioRepository regimenRepository;
    private final CategoriaContribuyenteRepository categoriaRepository;
    private final ObligacionRepository obligacionRepository;
    private final PeriodoObligacionRepository periodoRepository;
    private final ContribuyenteMapper contribuyenteMapper;
    private final ObligacionMapper obligacionMapper;

    @Transactional
    public ContribuyenteResponse crear(CrearContribuyenteRequest req) {
        contribuyenteRepository.findByNit(req.nit()).ifPresent(existente -> {
            throw new ConflictoRecursoException(
                "Ya existe un contribuyente con ese NIT"
            ).con("nit", existente.getNit())
             .con("denominacionExistente", existente.getDenominacion())
             .con("contribuyenteId", existente.getId());
        });

        TipoContribuyente tipo = tipoRepository.findById(req.tipoContribuyenteId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("TipoContribuyente", req.tipoContribuyenteId()));
        ActividadEconomica actividad = actividadRepository.findById(req.actividadEconomicaId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("ActividadEconomica", req.actividadEconomicaId()));
        RegimenTributario regimen = regimenRepository.findById(req.regimenId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("RegimenTributario", req.regimenId()));
        CategoriaContribuyente categoria = categoriaRepository.findById(req.categoriaId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("CategoriaContribuyente", req.categoriaId()));

        validarCoherenciaTipoNombres(tipo, req);

        Contribuyente c = new Contribuyente();
        c.setNit(req.nit());
        c.setTipoContribuyente(tipo);
        c.setRazonSocial(req.razonSocial());
        c.setNombres(req.nombres());
        c.setApellidoPaterno(req.apellidoPaterno());
        c.setApellidoMaterno(req.apellidoMaterno());
        c.setDenominacion(calcularDenominacion(tipo, req));
        c.setDomicilioFiscal(req.domicilioFiscal());
        c.setActividadEconomica(actividad);
        c.setRegimen(regimen);
        c.setCategoria(categoria);
        c.setEmail(req.email());
        c.setTelefono(req.telefono());
        c.setFechaInicioActividades(req.fechaInicioActividades());
        c.setEstado(EstadoContribuyente.ACTIVO);
        c.setFechaEfectoEstado(LocalDate.now());

        return contribuyenteMapper.toResponse(contribuyenteRepository.save(c));
    }

    @Transactional
    public ContribuyenteResponse actualizar(Long id, ActualizarContribuyenteRequest req) {
        Contribuyente c = obtenerEntidad(id);
        ActividadEconomica actividad = actividadRepository.findById(req.actividadEconomicaId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("ActividadEconomica", req.actividadEconomicaId()));

        c.setDomicilioFiscal(req.domicilioFiscal());
        c.setActividadEconomica(actividad);
        c.setEmail(req.email());
        c.setTelefono(req.telefono());

        return contribuyenteMapper.toResponse(contribuyenteRepository.save(c));
    }

    @Transactional
    public ContribuyenteResponse cambiarRegimen(Long id, CambiarRegimenRequest req) {
        Contribuyente c = obtenerEntidad(id);

        RegimenTributario nuevoRegimen = regimenRepository.findById(req.regimenId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("RegimenTributario", req.regimenId()));

        if (nuevoRegimen.isEspecial()) {
            List<Obligacion> obligacionesVigentes = obligacionRepository
                .findByContribuyenteIdAndDeletedFalse(c.getId());
            boolean tieneImpuestosGenerales = obligacionesVigentes.stream()
                .anyMatch(o -> IMPUESTOS_NO_PERMITIDOS_EN_REGIMEN_ESPECIAL.contains(o.getImpuesto().getCodigo()));
            if (tieneImpuestosGenerales) {
                throw new ReglaNegocioException(
                    "El contribuyente tiene obligaciones de IVA/IT/IUE incompatibles con el regimen especial. Cese esas obligaciones antes de cambiar de regimen"
                );
            }
        }

        c.setRegimen(nuevoRegimen);
        if (req.categoriaId() != null) {
            CategoriaContribuyente nuevaCat = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("CategoriaContribuyente", req.categoriaId()));
            c.setCategoria(nuevaCat);
        }
        c.setFechaEfectoEstado(req.fechaEfecto());

        return contribuyenteMapper.toResponse(contribuyenteRepository.save(c));
    }

    @Transactional
    public ContribuyenteResponse darDeBaja(Long id, LocalDate fechaEfecto) {
        Contribuyente c = obtenerEntidad(id);
        c.setEstado(EstadoContribuyente.INACTIVO);
        c.setFechaEfectoEstado(fechaEfecto == null ? LocalDate.now() : fechaEfecto);
        c.setDeleted(true);
        return contribuyenteMapper.toResponse(contribuyenteRepository.save(c));
    }

    @Transactional
    public ContribuyenteResponse reactivar(Long id, LocalDate fechaEfecto) {
        Contribuyente c = contribuyenteRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", id));
        c.setEstado(EstadoContribuyente.ACTIVO);
        c.setFechaEfectoEstado(fechaEfecto == null ? LocalDate.now() : fechaEfecto);
        c.setDeleted(false);
        c.setDeletedIn(null);
        c.setDeletedBy(null);
        return contribuyenteMapper.toResponse(contribuyenteRepository.save(c));
    }

    @Transactional(readOnly = true)
    public ContribuyenteResponse obtener(Long id) {
        // Nivel 2 de autorizacion: un CONTRIBUYENTE solo puede ver su propia ficha
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(id)) {
                throw new AccesoDenegadoException("Solo puede consultar su propia ficha de contribuyente");
            }
        }
        Contribuyente c = obtenerEntidad(id);
        List<Obligacion> obligaciones = obligacionRepository.findByContribuyenteIdAndDeletedFalseOrderByFechaInicioDesc(id);
        List<ObligacionResumenResponse> resumen = obligaciones.stream()
            .map(o -> obligacionMapper.toResumen(o, proximoVencimiento(o.getId())))
            .toList();
        return contribuyenteMapper.toResponseConObligaciones(c, resumen);
    }

    @Transactional(readOnly = true)
    public PageResponse<ContribuyenteResumenResponse> buscar(String nit,
                                                             String denominacion,
                                                             Long regimenId,
                                                             Long categoriaId,
                                                             EstadoContribuyente estado,
                                                             Boolean sinUsuario,
                                                             Pageable pageable) {
        Page<Contribuyente> page = contribuyenteRepository.findAll(
            ContribuyenteSpecifications.filtrar(nit, denominacion, regimenId, categoriaId, estado, false, sinUsuario),
            pageable
        );
        return PageResponse.desde(page.map(contribuyenteMapper::toResumen));
    }

    public Contribuyente obtenerEntidad(Long id) {
        Contribuyente c = contribuyenteRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", id));
        if (c.isDeleted()) {
            throw RecursoNoEncontradoException.de("Contribuyente", id);
        }
        return c;
    }

    private LocalDate proximoVencimiento(Long obligacionId) {
        return periodoRepository
            .findFirstByObligacionIdAndFechaVencimientoGreaterThanEqualOrderByFechaVencimientoAsc(obligacionId, LocalDate.now())
            .map(p -> p.getFechaVencimiento())
            .orElse(null);
    }

    private void validarCoherenciaTipoNombres(TipoContribuyente tipo, CrearContribuyenteRequest req) {
        String codigo = tipo.getCodigo();

        if (PERSONA_JURIDICA.equals(codigo) || EMPRESA_UNIPERSONAL.equals(codigo)) {
            if (req.razonSocial() == null || req.razonSocial().isBlank()) {
                throw new ReglaNegocioException("Persona juridica/unipersonal requiere razon social");
            }
        } else if (PERSONA_NATURAL.equals(codigo)) {
            if (req.nombres() == null || req.nombres().isBlank()
                || req.apellidoPaterno() == null || req.apellidoPaterno().isBlank()) {
                throw new ReglaNegocioException("Persona natural requiere nombres y apellido paterno");
            }
        }
    }

    private String calcularDenominacion(TipoContribuyente tipo, CrearContribuyenteRequest req) {
        String codigo = tipo.getCodigo();
        if (PERSONA_JURIDICA.equals(codigo) || EMPRESA_UNIPERSONAL.equals(codigo)) {
            return req.razonSocial();
        }
        StringBuilder sb = new StringBuilder();
        if (req.nombres() != null) sb.append(req.nombres().trim());
        if (req.apellidoPaterno() != null) sb.append(' ').append(req.apellidoPaterno().trim());
        if (req.apellidoMaterno() != null && !req.apellidoMaterno().isBlank()) {
            sb.append(' ').append(req.apellidoMaterno().trim());
        }
        return sb.toString().trim();
    }
}
