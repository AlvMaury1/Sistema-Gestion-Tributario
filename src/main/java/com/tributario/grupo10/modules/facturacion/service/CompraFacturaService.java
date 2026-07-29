package com.tributario.grupo10.modules.facturacion.service;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.facturacion.dto.request.RegistrarCompraFacturaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.CompraFacturaResponse;
import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoCompraFactura;
import com.tributario.grupo10.modules.facturacion.mapper.CompraFacturaMapper;
import com.tributario.grupo10.modules.facturacion.repository.CompraFacturaRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CompraFacturaService {

    private static final String CODIGO_IMPUESTO_IVA = "IVA";
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final CompraFacturaRepository compraRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final CompraFacturaMapper compraFacturaMapper;
    private final AuditoriaService auditoriaService;

    @Transactional
    public CompraFacturaResponse registrar(Long contribuyenteId, RegistrarCompraFacturaRequest req) {
        verificarPropiedad(contribuyenteId);
        Contribuyente c = contribuyenteRepository.findById(contribuyenteId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", contribuyenteId));

        if (compraRepository.existsByContribuyenteIdAndEmisorNitAndNumeroFactura(
            contribuyenteId, req.emisorNit(), req.numeroFactura())) {
            throw new ConflictoRecursoException("Ya registro esta factura de compra")
                .con("emisorNit", req.emisorNit())
                .con("numeroFactura", req.numeroFactura());
        }

        BigDecimal alicuotaPorcentaje = resolverAlicuotaIvaEnFecha(req.fechaEmision());
        BigDecimal factor = alicuotaPorcentaje.divide(CIEN, 6, RoundingMode.HALF_UP);
        BigDecimal exento = req.importeExento() != null ? req.importeExento().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal baseGravada = req.importeTotal().subtract(exento).setScale(2, RoundingMode.HALF_UP);
        BigDecimal importeIva = baseGravada.multiply(factor).setScale(2, RoundingMode.HALF_UP);

        CompraFactura compra = new CompraFactura();
        compra.setContribuyente(c);
        compra.setEmisorNit(req.emisorNit());
        compra.setEmisorRazonSocial(req.emisorRazonSocial());
        compra.setNumeroFactura(req.numeroFactura());
        compra.setAutorizacionExterna(req.autorizacionExterna());
        compra.setFechaEmision(req.fechaEmision());
        compra.setPeriodoAnio((short) req.fechaEmision().getYear());
        compra.setPeriodoMes((short) req.fechaEmision().getMonthValue());
        compra.setImporteTotal(req.importeTotal().setScale(2, RoundingMode.HALF_UP));
        compra.setImporteExento(exento);
        compra.setImporteBaseIva(baseGravada);
        compra.setImporteIva(importeIva);
        compra.setEstado(EstadoCompraFactura.REGISTRADA);
        CompraFactura guardada = compraRepository.save(compra);

        auditoriaService.registrar(AccionAuditoria.CREAR, "CompraFactura", guardada.getId(),
            "Compra registrada emisor=%s factura=%d contribuyente=%d".formatted(
                req.emisorNit(), req.numeroFactura(), contribuyenteId));

        return compraFacturaMapper.toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public PageResponse<CompraFacturaResponse> listar(Long contribuyenteId, Short anio, Short mes, Pageable pageable) {
        verificarPropiedad(contribuyenteId);
        Page<CompraFacturaResponse> page;
        if (anio != null && mes != null) {
            page = compraRepository.findByContribuyenteIdAndPeriodoAnioAndPeriodoMes(contribuyenteId, anio, mes, pageable)
                .map(compraFacturaMapper::toResponse);
        } else {
            page = compraRepository.findByContribuyenteId(contribuyenteId, pageable)
                .map(compraFacturaMapper::toResponse);
        }
        return PageResponse.desde(page);
    }

    @Transactional(readOnly = true)
    public java.util.List<CompraFactura> listarRegistradasDelPeriodo(Long contribuyenteId, Short anio, Short mes) {
        return compraRepository.findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
            contribuyenteId, anio, mes, EstadoCompraFactura.REGISTRADA
        );
    }

    @Transactional(readOnly = true)
    public java.util.List<CompraFactura> buscarPorIds(java.util.List<Long> ids) {
        return compraRepository.findAllById(ids);
    }

    @Transactional
    public void marcarComoDeclaradas(java.util.List<CompraFactura> compras) {
        for (CompraFactura c : compras) {
            c.setEstado(EstadoCompraFactura.DECLARADA);
        }
        compraRepository.saveAll(compras);
    }

    private BigDecimal resolverAlicuotaIvaEnFecha(java.time.LocalDate fecha) {
        Impuesto iva = impuestoRepository.findByCodigo(CODIGO_IMPUESTO_IVA)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IVA no configurado"));
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(iva.getId(), fecha)
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "No hay alicuota IVA vigente en la fecha " + fecha));
        return alicuota.getPorcentaje();
    }

    private void verificarPropiedad(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("No puede operar compras de otro contribuyente");
            }
        }
    }
}
