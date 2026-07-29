package com.tributario.grupo10.modules.declaracion.service;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.modules.declaracion.dto.request.AbrirDeclaracionRequest;
import com.tributario.grupo10.modules.declaracion.dto.request.ActualizarComprasRequest;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleCompra;
import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleVenta;
import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.event.DeclaracionPresentadaEvent;
import com.tributario.grupo10.modules.declaracion.mapper.DeclaracionMapper;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleCompraRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleVentaRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.declaracion.util.NumeroOrdenGenerator;
import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.service.CompraFacturaService;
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
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeclaracionIvaService {

    private static final String CODIGO_IMPUESTO_IVA = "IVA";
    private static final String FORMULARIO_IVA = "F-200";

    private final DeclaracionRepository declaracionRepository;
    private final DeclaracionDetalleVentaRepository ventaRepository;
    private final DeclaracionDetalleCompraRepository compraRepository;
    private final DeclaracionMapper declaracionMapper;
    private final DeclaracionAccessHelper accessHelper;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final PeriodoObligacionRepository periodoObligacionRepository;
    private final FacturaService facturaService;
    private final CompraFacturaService compraFacturaService;
    private final NumeroOrdenGenerator numeroOrdenGenerator;
    private final AuditoriaService auditoriaService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public DeclaracionResponse abrir(Long contribuyenteId, AbrirDeclaracionRequest req) {
        Long id = accessHelper.resolverContribuyenteId(contribuyenteId);
        Contribuyente c = accessHelper.obtenerContribuyentePropio(id);
        PeriodoObligacion periodo = accessHelper.obtenerPeriodo(req.periodoObligacionId());
        if (!periodo.getObligacion().getContribuyente().getId().equals(id)) {
            throw new ConflictoRecursoException("El periodo no pertenece al contribuyente")
                .con("periodoObligacionId", req.periodoObligacionId());
        }
        Impuesto iva = impuestoRepository.findByCodigo(CODIGO_IMPUESTO_IVA)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IVA no configurado"));
        if (!periodo.getObligacion().getImpuesto().getId().equals(iva.getId())) {
            throw new ReglaNegocioException("El periodo indicado no corresponde al impuesto IVA");
        }
        declaracionRepository.findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndEstadoNot(
            id, iva.getId(), periodo.getAnio(), periodo.getNumeroPeriodo(), EstadoDeclaracion.ANULADA
        ).ifPresent(existente -> {
            throw new ConflictoRecursoException("Ya existe una declaracion IVA para ese periodo")
                .con("declaracionId", existente.getId())
                .con("estado", existente.getEstado().name());
        });

        LocalDate fechaReferencia = LocalDate.of(periodo.getAnio().intValue(), periodo.getNumeroPeriodo().intValue(), 1);
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(iva.getId(), fechaReferencia)
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "No hay alicuota IVA vigente para el periodo " + fechaReferencia));

        Declaracion d = new Declaracion();
        d.setContribuyente(c);
        d.setImpuesto(iva);
        d.setTipo(TipoDeclaracion.IVA_MENSUAL);
        d.setPeriodoObligacion(periodo);
        d.setAnio(periodo.getAnio());
        d.setNumeroPeriodo(periodo.getNumeroPeriodo());
        d.setFormulario(FORMULARIO_IVA);
        d.setAlicuotaAplicada(alicuota.getPorcentaje());
        d.setNumeroOrden(numeroOrdenGenerator.siguiente());
        d.setEstado(EstadoDeclaracion.BORRADOR);
        Declaracion guardada = declaracionRepository.save(d);

        precargarVentas(guardada, id);
        recalcularTotalesInternos(guardada);
        declaracionRepository.save(guardada);

        auditoriaService.registrar(AccionAuditoria.CREAR, "Declaracion", guardada.getId(),
            "IVA BORRADOR abierta contribuyente=%d periodo=%d/%d".formatted(id, periodo.getAnio(), periodo.getNumeroPeriodo()));

        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse actualizarCompras(Long declaracionId, ActualizarComprasRequest req) {
        Declaracion d = obtenerBorrador(declaracionId);
        Long contribuyenteId = d.getContribuyente().getId();

        List<CompraFactura> compras = req.compraFacturaIds() == null || req.compraFacturaIds().isEmpty()
            ? new ArrayList<>()
            : compraFacturaService.buscarPorIds(req.compraFacturaIds());
        for (CompraFactura c : compras) {
            if (!c.getContribuyente().getId().equals(contribuyenteId)) {
                throw new ConflictoRecursoException("Una compra no pertenece al contribuyente")
                    .con("compraFacturaId", c.getId());
            }
            if (!c.getPeriodoAnio().equals(d.getAnio()) || !c.getPeriodoMes().equals(d.getNumeroPeriodo())) {
                throw new ReglaNegocioException("La compra %d no corresponde al periodo de la declaracion".formatted(c.getId()));
            }
        }

        compraRepository.deleteByDeclaracionId(declaracionId);
        for (CompraFactura c : compras) {
            DeclaracionDetalleCompra det = new DeclaracionDetalleCompra();
            det.setDeclaracion(d);
            det.setCompraFactura(c);
            compraRepository.save(det);
        }

        recalcularTotalesInternos(d);
        Declaracion guardada = declaracionRepository.save(d);
        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse calcular(Long declaracionId) {
        Declaracion d = obtenerBorrador(declaracionId);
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

        List<DeclaracionDetalleCompra> compras = compraRepository.findByDeclaracionId(declaracionId);
        List<CompraFactura> comprasEntidades = compras.stream().map(DeclaracionDetalleCompra::getCompraFactura).toList();
        if (!comprasEntidades.isEmpty()) {
            compraFacturaService.marcarComoDeclaradas(comprasEntidades);
        }

        Declaracion guardada = declaracionRepository.save(d);

        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "Declaracion", guardada.getId(),
            "IVA PRESENTADA orden=%s determinado=%s".formatted(guardada.getNumeroOrden(), guardada.getImpuestoDeterminado()));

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
        List<DeclaracionDetalleCompra> compras = compraRepository.findByDeclaracionId(d.getId());

        BigDecimal totalVentasGravadas = BigDecimal.ZERO;
        BigDecimal totalVentasExentas = BigDecimal.ZERO;
        BigDecimal debito = BigDecimal.ZERO;
        for (DeclaracionDetalleVenta v : ventas) {
            Factura f = v.getFactura();
            totalVentasGravadas = totalVentasGravadas.add(f.getImporteBaseIva());
            totalVentasExentas = totalVentasExentas.add(f.getImporteExento());
            debito = debito.add(f.getImporteIva());
        }

        BigDecimal totalComprasGravadas = BigDecimal.ZERO;
        BigDecimal credito = BigDecimal.ZERO;
        for (DeclaracionDetalleCompra c : compras) {
            CompraFactura cf = c.getCompraFactura();
            totalComprasGravadas = totalComprasGravadas.add(cf.getImporteBaseIva());
            credito = credito.add(cf.getImporteIva());
        }

        BigDecimal diferencia = debito.subtract(credito);
        BigDecimal determinado = diferencia.signum() > 0 ? diferencia : BigDecimal.ZERO;
        BigDecimal saldoFavor = diferencia.signum() < 0 ? diferencia.negate() : BigDecimal.ZERO;

        d.setTotalVentasGravadas(totalVentasGravadas.setScale(2, RoundingMode.HALF_UP));
        d.setTotalVentasExentas(totalVentasExentas.setScale(2, RoundingMode.HALF_UP));
        d.setTotalComprasGravadas(totalComprasGravadas.setScale(2, RoundingMode.HALF_UP));
        d.setDebitoFiscal(debito.setScale(2, RoundingMode.HALF_UP));
        d.setCreditoFiscal(credito.setScale(2, RoundingMode.HALF_UP));
        d.setImpuestoDeterminado(determinado.setScale(2, RoundingMode.HALF_UP));
        d.setSaldoAFavorPeriodo(saldoFavor.setScale(2, RoundingMode.HALF_UP));
    }

    private DeclaracionResponse construirResponse(Declaracion d) {
        return declaracionMapper.toResponse(
            d,
            ventaRepository.findByDeclaracionId(d.getId()),
            compraRepository.findByDeclaracionId(d.getId())
        );
    }
}
