package com.tributario.grupo10.modules.facturacion.service;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.facturacion.dto.request.AnularFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.request.DetalleFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.request.EmitirFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResumenResponse;
import com.tributario.grupo10.modules.facturacion.entity.AutorizacionFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.DetalleFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import com.tributario.grupo10.modules.facturacion.entity.TipoFactura;
import com.tributario.grupo10.modules.facturacion.mapper.FacturaMapper;
import com.tributario.grupo10.modules.facturacion.repository.FacturaRepository;
import com.tributario.grupo10.modules.facturacion.util.CufGeneratorService;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.FacturaAnuladaException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private static final String CODIGO_IMPUESTO_IVA = "IVA";
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final String URL_VERIFICACION_BASE = "https://sgtref.local/verificar-factura/";

    private final FacturaRepository facturaRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final PuntoVentaService puntoVentaService;
    private final AutorizacionFacturacionService autorizacionFacturacionService;
    private final CufGeneratorService cufGeneratorService;
    private final FacturaMapper facturaMapper;
    private final AuditoriaService auditoriaService;

    @Transactional
    public FacturaResponse emitir(Long contribuyenteId, EmitirFacturaRequest req) {
        verificarPropiedad(contribuyenteId);
        Contribuyente contribuyente = contribuyenteRepository.findById(contribuyenteId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", contribuyenteId));

        PuntoVenta puntoVenta = puntoVentaService.obtenerEntidadPropia(req.puntoVentaId(), contribuyenteId);
        AutorizacionFacturacion autorizacion = autorizacionFacturacionService.obtenerOEmitir(contribuyente, puntoVenta);

        LocalDateTime fechaEmision = req.fechaEmision() != null ? req.fechaEmision() : LocalDateTime.now();
        BigDecimal alicuotaPorcentaje = resolverAlicuotaIvaEnFecha(fechaEmision.toLocalDate().atStartOfDay());

        Factura factura = new Factura();
        factura.setContribuyente(contribuyente);
        factura.setPuntoVenta(puntoVenta);
        factura.setAutorizacion(autorizacion);
        factura.setTipo(req.tipo() != null ? req.tipo() : TipoFactura.COMPRA_VENTA);
        factura.setFechaEmision(fechaEmision);
        factura.setPeriodoAnio((short) fechaEmision.getYear());
        factura.setPeriodoMes((short) fechaEmision.getMonthValue());
        factura.setReceptorNit(req.receptorNit());
        factura.setReceptorRazonSocial(req.receptorRazonSocial());
        factura.setReceptorDocumento(req.receptorDocumento());
        factura.setMoneda("BOB");
        factura.setTipoCambio(new BigDecimal("1.0000"));

        short numeroLinea = 1;
        BigDecimal subtotalTotal = BigDecimal.ZERO;
        BigDecimal descuentoTotal = BigDecimal.ZERO;
        BigDecimal exentoTotal = BigDecimal.ZERO;
        BigDecimal netoTotal = BigDecimal.ZERO;

        for (DetalleFacturaRequest dr : req.detalles()) {
            DetalleFactura d = new DetalleFactura();
            d.setNumeroLinea(numeroLinea++);
            d.setDescripcion(dr.descripcion());
            d.setUnidadMedida(dr.unidadMedida() != null ? dr.unidadMedida() : "UNIDAD");
            d.setCantidad(dr.cantidad());
            d.setPrecioUnitario(dr.precioUnitario());
            BigDecimal subtotalLinea = dr.cantidad().multiply(dr.precioUnitario()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal descuentoLinea = dr.descuento() != null ? dr.descuento().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            boolean exentoLinea = Boolean.TRUE.equals(dr.exento());
            d.setSubtotal(subtotalLinea);
            d.setDescuento(descuentoLinea);
            d.setExento(exentoLinea);
            factura.agregarDetalle(d);

            subtotalTotal = subtotalTotal.add(subtotalLinea);
            descuentoTotal = descuentoTotal.add(descuentoLinea);
            BigDecimal netoLinea = subtotalLinea.subtract(descuentoLinea);
            if (exentoLinea) {
                exentoTotal = exentoTotal.add(netoLinea);
            } else {
                netoTotal = netoTotal.add(netoLinea);
            }
        }

        BigDecimal total = subtotalTotal.subtract(descuentoTotal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal importeBaseIva = netoTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal factorAlicuota = alicuotaPorcentaje.divide(CIEN, 6, RoundingMode.HALF_UP);
        BigDecimal importeIva = importeBaseIva.multiply(factorAlicuota).setScale(2, RoundingMode.HALF_UP);

        factura.setSubtotal(subtotalTotal.setScale(2, RoundingMode.HALF_UP));
        factura.setDescuento(descuentoTotal.setScale(2, RoundingMode.HALF_UP));
        factura.setImporteExento(exentoTotal.setScale(2, RoundingMode.HALF_UP));
        factura.setImporteBaseIva(importeBaseIva);
        factura.setImporteIva(importeIva);
        factura.setTotal(total);
        factura.setEstado(EstadoFactura.VIGENTE);

        Long siguienteNumero = facturaRepository.findMaxNumeroByPuntoVenta(puntoVenta.getId()) + 1L;
        factura.setNumero(siguienteNumero);

        String cuf = cufGeneratorService.generar(
            contribuyente.getNit(),
            fechaEmision,
            puntoVenta.getNumero(),
            autorizacion.getModalidad(),
            factura.getTipo(),
            siguienteNumero,
            puntoVenta.getNumero()
        );
        factura.setCuf(cuf);
        factura.setQrUrl(URL_VERIFICACION_BASE + cuf);

        Factura guardada = facturaRepository.save(factura);

        auditoriaService.registrar(AccionAuditoria.CREAR, "Factura", guardada.getId(),
            "Factura %d PV %d contribuyente %d CUF=%s total=%s".formatted(
                siguienteNumero, puntoVenta.getNumero(), contribuyenteId, cuf, total));

        return facturaMapper.toResponse(guardada);
    }

    @Transactional
    public FacturaResponse anular(Long facturaId, AnularFacturaRequest req) {
        Factura factura = facturaRepository.findById(facturaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Factura", facturaId));
        verificarPropiedad(factura.getContribuyente().getId());
        if (factura.getEstado() != EstadoFactura.VIGENTE) {
            throw new FacturaAnuladaException("La factura no esta vigente y no puede anularse");
        }
        factura.setEstado(EstadoFactura.ANULADA);
        factura.setFechaAnulacion(LocalDateTime.now());
        factura.setMotivoAnulacion(req.motivo());
        Factura guardada = facturaRepository.save(factura);
        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "Factura", facturaId,
            "Anulada: %s".formatted(req.motivo()));
        return facturaMapper.toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public FacturaResponse obtener(Long facturaId) {
        Factura factura = facturaRepository.findById(facturaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Factura", facturaId));
        verificarPropiedadLectura(factura.getContribuyente().getId());
        return facturaMapper.toResponse(factura);
    }

    @Transactional(readOnly = true)
    public PageResponse<FacturaResumenResponse> listar(Long contribuyenteId, Short anio, Short mes, Pageable pageable) {
        verificarPropiedadLectura(contribuyenteId);
        Page<FacturaResumenResponse> page;
        if (anio != null && mes != null) {
            page = facturaRepository.findByContribuyenteIdAndPeriodoAnioAndPeriodoMes(contribuyenteId, anio, mes, pageable)
                .map(facturaMapper::toResumen);
        } else {
            page = facturaRepository.findByContribuyenteId(contribuyenteId, pageable)
                .map(facturaMapper::toResumen);
        }
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public byte[] datosQr(Long facturaId) {
        Factura factura = facturaRepository.findById(facturaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Factura", facturaId));
        verificarPropiedadLectura(factura.getContribuyente().getId());
        return factura.getQrUrl().getBytes();
    }

    public Factura obtenerEntidad(Long facturaId) {
        return facturaRepository.findById(facturaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Factura", facturaId));
    }

    @Transactional(readOnly = true)
    public List<Factura> listarVigentesDelPeriodo(Long contribuyenteId, Short anio, Short mes) {
        return facturaRepository.findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
            contribuyenteId, anio, mes, EstadoFactura.VIGENTE
        );
    }

    private BigDecimal resolverAlicuotaIvaEnFecha(LocalDateTime fecha) {
        Impuesto iva = impuestoRepository.findByCodigo(CODIGO_IMPUESTO_IVA)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IVA no configurado"));
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(iva.getId(), fecha.toLocalDate())
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "No hay alicuota IVA vigente en la fecha " + fecha.toLocalDate()));
        return alicuota.getPorcentaje();
    }

    private void verificarPropiedad(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("No puede operar facturas de otro contribuyente");
            }
        }
    }

    private void verificarPropiedadLectura(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("No puede consultar facturas de otro contribuyente");
            }
        }
    }

}
