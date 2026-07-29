package com.tributario.grupo10.modules.pago.service;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.pago.dto.response.BoletaResponse;
import com.tributario.grupo10.modules.pago.dto.response.BoletaSummary;
import com.tributario.grupo10.modules.pago.entity.BoletaPago;
import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.TipoBoleta;
import com.tributario.grupo10.modules.pago.mapper.BoletaPagoMapper;
import com.tributario.grupo10.modules.pago.repository.BoletaPagoRepository;
import com.tributario.grupo10.modules.pago.util.DeudaTributaria;
import com.tributario.grupo10.modules.pago.util.DeudaTributariaCalculator;
import com.tributario.grupo10.modules.pago.util.NumeroBoletaGenerator;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoletaPagoService {

    private static final int DIAS_VENCIMIENTO_BOLETA = 15;

    private final BoletaPagoRepository boletaPagoRepository;
    private final DeclaracionRepository declaracionRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ImpuestoRepository impuestoRepository;
    private final BoletaPagoMapper boletaPagoMapper;
    private final NumeroBoletaGenerator numeroBoletaGenerator;
    private final UfvService ufvService;
    private final DeudaTributariaCalculator deudaCalculator;
    private final AuditoriaService auditoriaService;

    @Transactional
    public Optional<BoletaResponse> generarDesdeDeclaracion(Long declaracionId) {
        Declaracion d = declaracionRepository.findById(declaracionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Declaracion", declaracionId));

        if (d.getImpuestoDeterminado() == null || d.getImpuestoDeterminado().signum() <= 0) {
            return Optional.empty();
        }

        Optional<BoletaPago> existente = boletaPagoRepository.findByDeclaracionIdAndTipoBoleta(
            declaracionId, TipoBoleta.DECLARACION);
        if (existente.isPresent()) {
            return Optional.of(boletaPagoMapper.toResponse(existente.get()));
        }

        LocalDate fechaVencimientoOriginal = resolverFechaVencimiento(d);
        LocalDate hoy = LocalDate.now();
        DeudaTributaria deuda = deudaCalculator.calcular(
            d.getImpuestoDeterminado(),
            fechaVencimientoOriginal,
            hoy,
            ufvService
        );

        BoletaPago b = new BoletaPago();
        b.setNumeroBoleta(numeroBoletaGenerator.siguiente());
        b.setContribuyente(d.getContribuyente());
        b.setDeclaracion(d);
        b.setTipoBoleta(TipoBoleta.DECLARACION);
        b.setImpuesto(d.getImpuesto());
        b.setAnio(d.getAnio());
        b.setNumeroPeriodo(d.getNumeroPeriodo());
        b.setImportePrincipal(deuda.principal());
        b.setImporteIntereses(deuda.intereses());
        b.setImporteMultas(deuda.multa());
        b.setImporteTotal(deuda.total());
        b.setFechaVencimiento(hoy.plusDays(DIAS_VENCIMIENTO_BOLETA));
        b.setFechaGeneracion(LocalDateTime.now());
        b.setEstado(EstadoBoleta.PENDIENTE);
        b.setUfvVencimiento(deuda.ufvVencimiento());
        b.setDiasMora((short) Math.min(deuda.diasMora(), Short.MAX_VALUE));
        b.setQrData("sgtref://boleta/" + b.getNumeroBoleta() + "?monto=" + deuda.total().toPlainString());

        BoletaPago guardada = boletaPagoRepository.save(b);

        auditoriaService.registrar(AccionAuditoria.CREAR, "BoletaPago", guardada.getId(),
            "Boleta %s generada por declaracion %d monto=%s".formatted(
                guardada.getNumeroBoleta(), declaracionId, deuda.total()));

        return Optional.of(boletaPagoMapper.toResponse(guardada));
    }

    @Transactional
    public BoletaResponse generarBoletaFiscalizacion(Long ordenId,
                                                     Long contribuyenteId,
                                                     Long impuestoId,
                                                     Short anio,
                                                     Short periodo,
                                                     BigDecimal montoDeterminado,
                                                     LocalDate fechaVencimientoOriginal) {
        Contribuyente contribuyente = contribuyenteRepository.findById(contribuyenteId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", contribuyenteId));
        Impuesto impuesto = impuestoRepository.findById(impuestoId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Impuesto", impuestoId));

        LocalDate hoy = LocalDate.now();
        DeudaTributaria deuda = deudaCalculator.calcular(
            montoDeterminado, fechaVencimientoOriginal, hoy, ufvService
        );

        BoletaPago b = new BoletaPago();
        b.setNumeroBoleta(numeroBoletaGenerator.siguiente());
        b.setContribuyente(contribuyente);
        b.setDeclaracion(null);
        b.setTipoBoleta(TipoBoleta.FISCALIZACION);
        b.setImpuesto(impuesto);
        b.setAnio(anio);
        b.setNumeroPeriodo(periodo);
        b.setImportePrincipal(deuda.principal());
        b.setImporteIntereses(deuda.intereses());
        b.setImporteMultas(deuda.multa());
        b.setImporteTotal(deuda.total());
        b.setFechaVencimiento(hoy.plusDays(DIAS_VENCIMIENTO_BOLETA));
        b.setFechaGeneracion(LocalDateTime.now());
        b.setEstado(EstadoBoleta.PENDIENTE);
        b.setUfvVencimiento(deuda.ufvVencimiento());
        b.setDiasMora((short) Math.min(deuda.diasMora(), Short.MAX_VALUE));
        b.setQrData("sgtref://boleta/" + b.getNumeroBoleta() + "?monto=" + deuda.total().toPlainString());

        BoletaPago guardada = boletaPagoRepository.save(b);
        auditoriaService.registrar(AccionAuditoria.CREAR, "BoletaPago", guardada.getId(),
            "Boleta %s generada por fiscalizacion OV=%d monto=%s".formatted(
                guardada.getNumeroBoleta(), ordenId, deuda.total()));
        return boletaPagoMapper.toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public PageResponse<BoletaSummary> listarMisBoletas(Pageable pageable) {
        Long contribuyenteId = SecurityUtils.getCurrentContribuyenteId();
        if (contribuyenteId == null) {
            throw new AccesoDenegadoException("Usuario sin contribuyente asociado");
        }
        Page<BoletaSummary> page = boletaPagoRepository.findByContribuyenteId(contribuyenteId, pageable)
            .map(boletaPagoMapper::toSummary);
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<BoletaSummary> listarTodas(EstadoBoleta estado, TipoBoleta tipo, Long contribuyenteId, Pageable pageable) {
        Page<BoletaSummary> page = boletaPagoRepository.buscar(contribuyenteId, estado, tipo, pageable)
            .map(boletaPagoMapper::toSummary);
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        BoletaPago b = obtenerEntidad(id);
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(b.getContribuyente().getId())) {
                throw new AccesoDenegadoException("No puede consultar boletas de otro contribuyente");
            }
        }
        return boletaPagoMapper.toResponse(b);
    }

    public BoletaPago obtenerEntidad(Long id) {
        return boletaPagoRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("BoletaPago", id));
    }

    private LocalDate resolverFechaVencimiento(Declaracion d) {
        PeriodoObligacion po = d.getPeriodoObligacion();
        if (po != null && po.getFechaVencimiento() != null) {
            return po.getFechaVencimiento();
        }
        return LocalDate.of(d.getAnio().intValue(), d.getNumeroPeriodo().intValue(), 1).plusMonths(1);
    }
}
