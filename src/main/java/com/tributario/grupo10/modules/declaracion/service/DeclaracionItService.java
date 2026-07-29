package com.tributario.grupo10.modules.declaracion.service;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.modules.declaracion.dto.request.AbrirDeclaracionItRequest;
import com.tributario.grupo10.modules.declaracion.dto.request.CalcularItRequest;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleVenta;
import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.event.DeclaracionPresentadaEvent;
import com.tributario.grupo10.modules.declaracion.mapper.DeclaracionMapper;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleCompraRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleVentaRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.declaracion.util.NumeroOrdenGenerator;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.service.FacturaService;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.DeclaracionEstadoInvalidoException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeclaracionItService {

    private static final String CODIGO_IMPUESTO_IT = "IT";
    private static final String FORMULARIO_IT = "F-400";
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final DeclaracionRepository declaracionRepository;
    private final DeclaracionDetalleVentaRepository ventaRepository;
    private final DeclaracionDetalleCompraRepository compraRepository;
    private final DeclaracionMapper declaracionMapper;
    private final DeclaracionAccessHelper accessHelper;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final PeriodoObligacionRepository periodoObligacionRepository;
    private final FacturaService facturaService;
    private final NumeroOrdenGenerator numeroOrdenGenerator;
    private final AuditoriaService auditoriaService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public DeclaracionResponse abrir(Long contribuyenteId, AbrirDeclaracionItRequest req) {
        Long id = accessHelper.resolverContribuyenteId(contribuyenteId);
        Contribuyente c = accessHelper.obtenerContribuyentePropio(id);
        PeriodoObligacion periodo = accessHelper.obtenerPeriodo(req.periodoObligacionId());
        if (!periodo.getObligacion().getContribuyente().getId().equals(id)) {
            throw new ConflictoRecursoException("El periodo no pertenece al contribuyente")
                .con("periodoObligacionId", req.periodoObligacionId());
        }
        Impuesto it = impuestoRepository.findByCodigo(CODIGO_IMPUESTO_IT)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IT no configurado"));
        if (!periodo.getObligacion().getImpuesto().getId().equals(it.getId())) {
            throw new ReglaNegocioException("El periodo indicado no corresponde al impuesto IT");
        }
        declaracionRepository.findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndEstadoNot(
            id, it.getId(), periodo.getAnio(), periodo.getNumeroPeriodo(), EstadoDeclaracion.ANULADA
        ).ifPresent(existente -> {
            throw new ConflictoRecursoException("Ya existe una declaracion IT para ese periodo")
                .con("declaracionId", existente.getId());
        });

        LocalDate fechaReferencia = LocalDate.of(periodo.getAnio().intValue(), periodo.getNumeroPeriodo().intValue(), 1);
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(it.getId(), fechaReferencia)
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "No hay alicuota IT vigente para el periodo " + fechaReferencia));

        Declaracion d = new Declaracion();
        d.setContribuyente(c);
        d.setImpuesto(it);
        d.setTipo(TipoDeclaracion.IT_MENSUAL);
        d.setPeriodoObligacion(periodo);
        d.setAnio(periodo.getAnio());
        d.setNumeroPeriodo(periodo.getNumeroPeriodo());
        d.setFormulario(FORMULARIO_IT);
        d.setAlicuotaAplicada(alicuota.getPorcentaje());
        d.setNumeroOrden(numeroOrdenGenerator.siguiente());
        d.setIueCompensable(req.iueCompensable() != null ? req.iueCompensable() : BigDecimal.ZERO);
        d.setEstado(EstadoDeclaracion.BORRADOR);
        Declaracion guardada = declaracionRepository.save(d);

        precargarVentas(guardada, id);
        recalcularTotalesInternos(guardada);
        declaracionRepository.save(guardada);

        auditoriaService.registrar(AccionAuditoria.CREAR, "Declaracion", guardada.getId(),
            "IT BORRADOR abierta contribuyente=%d periodo=%d/%d".formatted(id, periodo.getAnio(), periodo.getNumeroPeriodo()));

        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse calcular(Long declaracionId, CalcularItRequest req) {
        Declaracion d = obtenerBorrador(declaracionId);
        if (req != null && req.iueCompensable() != null) {
            d.setIueCompensable(req.iueCompensable());
        }
        recalcularTotalesInternos(d);
        Declaracion guardada = declaracionRepository.save(d);
        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse presentar(Long declaracionId) {
        Declaracion d = obtenerBorrador(declaracionId);
        recalcularTotalesInternos(d);
        d.setEstado(EstadoDeclaracion.PRESENTADA);
        d.setFechaPresentacion(LocalDateTime.now());

        if (d.getPeriodoObligacion() != null) {
            PeriodoObligacion periodo = d.getPeriodoObligacion();
            periodo.setEstado(EstadoPeriodo.DECLARADO);
            periodoObligacionRepository.save(periodo);
        }

        Declaracion guardada = declaracionRepository.save(d);

        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "Declaracion", guardada.getId(),
            "IT PRESENTADA orden=%s determinado=%s".formatted(guardada.getNumeroOrden(), guardada.getImpuestoDeterminado()));

        eventPublisher.publishEvent(new DeclaracionPresentadaEvent(
            guardada.getId(),
            guardada.getContribuyente().getId(),
            guardada.getImpuesto().getId(),
            guardada.getTipo(),
            guardada.getAnio(),
            guardada.getNumeroPeriodo(),
            guardada.getNumeroOrden(),
            guardada.getImpuestoDeterminado(),
            guardada.getFechaPresentacion()
        ));

        return construirResponse(guardada);
    }

    private Declaracion obtenerBorrador(Long declaracionId) {
        Declaracion d = declaracionRepository.findById(declaracionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Declaracion", declaracionId));
        accessHelper.verificarPropiedad(d.getContribuyente().getId());
        if (d.getEstado() != EstadoDeclaracion.BORRADOR) {
            throw new DeclaracionEstadoInvalidoException(
                "La declaracion no esta en BORRADOR",
                d.getEstado().name(),
                EstadoDeclaracion.BORRADOR.name()
            );
        }
        return d;
    }

    private void precargarVentas(Declaracion d, Long contribuyenteId) {
        List<Factura> facturas = facturaService.listarVigentesDelPeriodo(contribuyenteId, d.getAnio(), d.getNumeroPeriodo());
        for (Factura f : facturas) {
            DeclaracionDetalleVenta det = new DeclaracionDetalleVenta();
            det.setDeclaracion(d);
            det.setFactura(f);
            ventaRepository.save(det);
        }
    }

    private void recalcularTotalesInternos(Declaracion d) {
        List<DeclaracionDetalleVenta> ventas = ventaRepository.findByDeclaracionId(d.getId());
        BigDecimal baseBruta = BigDecimal.ZERO;
        BigDecimal exentas = BigDecimal.ZERO;
        for (DeclaracionDetalleVenta v : ventas) {
            Factura f = v.getFactura();
            baseBruta = baseBruta.add(f.getSubtotal().subtract(f.getDescuento()));
            exentas = exentas.add(f.getImporteExento());
        }
        BigDecimal factor = d.getAlicuotaAplicada().divide(CIEN, 6, RoundingMode.HALF_UP);
        BigDecimal itBruto = baseBruta.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal compensable = d.getIueCompensable() != null ? d.getIueCompensable() : BigDecimal.ZERO;
        BigDecimal determinado = itBruto.subtract(compensable);
        if (determinado.signum() < 0) {
            determinado = BigDecimal.ZERO;
        }

        d.setTotalVentasGravadas(baseBruta.setScale(2, RoundingMode.HALF_UP));
        d.setTotalVentasExentas(exentas.setScale(2, RoundingMode.HALF_UP));
        d.setDebitoFiscal(itBruto);
        d.setCreditoFiscal(compensable.setScale(2, RoundingMode.HALF_UP));
        d.setImpuestoDeterminado(determinado.setScale(2, RoundingMode.HALF_UP));
    }

    private DeclaracionResponse construirResponse(Declaracion d) {
        return declaracionMapper.toResponse(
            d,
            ventaRepository.findByDeclaracionId(d.getId()),
            compraRepository.findByDeclaracionId(d.getId())
        );
    }
}
