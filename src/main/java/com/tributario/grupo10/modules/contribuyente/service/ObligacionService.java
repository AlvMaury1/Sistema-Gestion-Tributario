package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.service.ImpuestoService;
import com.tributario.grupo10.modules.contribuyente.dto.request.AsignarObligacionRequest;
import com.tributario.grupo10.modules.contribuyente.dto.request.CesarObligacionRequest;
import com.tributario.grupo10.modules.contribuyente.dto.response.ObligacionResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.PeriodoObligacionResponse;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ObligacionService {

    private static final Set<String> IMPUESTOS_GENERALES = Set.of("IVA", "IT", "IUE");

    private final ObligacionRepository obligacionRepository;
    private final ContribuyenteService contribuyenteService;
    private final ImpuestoService impuestoService;
    private final PeriodoObligacionService periodoService;

    @Transactional
    public ObligacionResponse asignar(AsignarObligacionRequest req) {
        Contribuyente contribuyente = contribuyenteService.obtenerEntidad(req.contribuyenteId());
        Impuesto impuesto = impuestoService.obtenerEntidad(req.impuestoId());

        validarCompatibilidadRegimenImpuesto(contribuyente.getRegimen(), impuesto);

        if (obligacionRepository.existsByContribuyenteIdAndImpuestoIdAndDeletedFalse(
                contribuyente.getId(), impuesto.getId())) {
            throw new ConflictoRecursoException(
                "Ya existe una obligacion vigente de este impuesto para el contribuyente"
            ).con("contribuyenteId", contribuyente.getId())
             .con("impuestoCodigo", impuesto.getCodigo());
        }

        Obligacion obligacion = new Obligacion();
        obligacion.setContribuyente(contribuyente);
        obligacion.setImpuesto(impuesto);
        obligacion.setFechaInicio(req.fechaInicio());

        Obligacion guardada = obligacionRepository.save(obligacion);
        periodoService.generarPeriodosExigibles(guardada);

        return toResponse(guardada);
    }

    @Transactional
    public ObligacionResponse cesar(Long obligacionId, CesarObligacionRequest req) {
        Obligacion obligacion = obligacionRepository.findById(obligacionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Obligacion", obligacionId));

        if (obligacion.isDeleted()) {
            throw new ReglaNegocioException("La obligacion ya esta cesada");
        }
        if (req.fechaFin().isBefore(obligacion.getFechaInicio())) {
            throw new ReglaNegocioException("fechaFin no puede ser anterior a fechaInicio");
        }

        obligacion.setFechaFin(req.fechaFin());
        obligacion.setDeleted(true);

        return toResponse(obligacionRepository.save(obligacion));
    }

    @Transactional(readOnly = true)
    public List<ObligacionResponse> listarPorContribuyente(Long contribuyenteId) {
        verificarAccesoAContribuyente(contribuyenteId);
        return obligacionRepository.findByContribuyenteIdAndDeletedFalseOrderByFechaInicioDesc(contribuyenteId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PeriodoObligacionResponse> listarPeriodosDeObligacion(Long obligacionId) {
        Obligacion obligacion = obligacionRepository.findById(obligacionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Obligacion", obligacionId));
        verificarAccesoAContribuyente(obligacion.getContribuyente().getId());
        return periodoService.listarPorObligacion(obligacionId);
    }

    private void verificarAccesoAContribuyente(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("Solo puede consultar sus propias obligaciones");
            }
        }
    }

    private void validarCompatibilidadRegimenImpuesto(RegimenTributario regimen, Impuesto impuesto) {
        if (regimen.isEspecial() && IMPUESTOS_GENERALES.contains(impuesto.getCodigo())) {
            throw new ReglaNegocioException(
                "El regimen %s no admite obligaciones de %s".formatted(regimen.getCodigo(), impuesto.getCodigo())
            );
        }
    }

    private ObligacionResponse toResponse(Obligacion o) {
        boolean vigente = !o.isDeleted() && (o.getFechaFin() == null || !o.getFechaFin().isBefore(LocalDate.now()));
        return new ObligacionResponse(
            o.getId(),
            o.getContribuyente().getId(),
            o.getImpuesto().getId(),
            o.getImpuesto().getCodigo(),
            o.getImpuesto().getNombre(),
            o.getImpuesto().getPeriodicidad(),
            o.getFechaInicio(),
            o.getFechaFin(),
            vigente
        );
    }
}
