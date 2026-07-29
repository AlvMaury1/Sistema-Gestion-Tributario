package com.tributario.grupo10.modules.fiscalizacion.service;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoPeriodo;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoCompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.repository.CompraFacturaRepository;
import com.tributario.grupo10.modules.facturacion.repository.FacturaRepository;
import com.tributario.grupo10.modules.fiscalizacion.dto.response.MotorResultadoResponse;
import com.tributario.grupo10.modules.fiscalizacion.entity.AlertaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.EstadoAlerta;
import com.tributario.grupo10.modules.fiscalizacion.entity.ReglaInconsistencia;
import com.tributario.grupo10.modules.fiscalizacion.entity.SeveridadAlerta;
import com.tributario.grupo10.modules.fiscalizacion.repository.AlertaInconsistenciaRepository;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MotorReglasFiscalizacion {

    private static final String CODIGO_IVA = "IVA";
    private static final int MIN_CEROS_CONSECUTIVOS = 3;

    private final AlertaInconsistenciaRepository alertaRepository;
    private final DeclaracionRepository declaracionRepository;
    private final FacturaRepository facturaRepository;
    private final CompraFacturaRepository compraFacturaRepository;
    private final ImpuestoRepository impuestoRepository;

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public MotorResultadoResponse detectar(LocalDate hasta) {
        int creadas = 0;
        int existentes = 0;
        int evaluados = 0;

        Impuesto iva = impuestoRepository.findByCodigo(CODIGO_IVA)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IVA no configurado"));

        List<PeriodoObligacion> pendientesVencidos = em.createQuery(
            """
            select p from PeriodoObligacion p
            where p.estado = :estado
              and p.fechaVencimiento < :hasta
              and p.obligacion.deleted = false
            """, PeriodoObligacion.class)
            .setParameter("estado", EstadoPeriodo.PENDIENTE)
            .setParameter("hasta", hasta)
            .getResultList();
        for (PeriodoObligacion p : pendientesVencidos) {
            evaluados++;
            Long contribuyenteId = p.getObligacion().getContribuyente().getId();
            Long impuestoId = p.getObligacion().getImpuesto().getId();
            String detalle = "Periodo %d/%d vencido el %s sin declaracion".formatted(
                p.getAnio(), p.getNumeroPeriodo(), p.getFechaVencimiento());
            if (crearOReconocer(ReglaInconsistencia.OMISO_DECLARACION, contribuyenteId, impuestoId,
                p.getAnio(), p.getNumeroPeriodo(), SeveridadAlerta.ALTA, null, detalle)) {
                creadas++;
            } else {
                existentes++;
            }
        }

        List<Declaracion> ivasPresentadas = declaracionRepository.findAll().stream()
            .filter(d -> d.getTipo() == TipoDeclaracion.IVA_MENSUAL
                      && d.getEstado() == EstadoDeclaracion.PRESENTADA)
            .toList();

        for (Declaracion d : ivasPresentadas) {
            evaluados++;
            Long contribuyenteId = d.getContribuyente().getId();
            Long impuestoId = d.getImpuesto().getId();

            List<Factura> facturas = facturaRepository
                .findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
                    contribuyenteId, d.getAnio(), d.getNumeroPeriodo(), EstadoFactura.VIGENTE);
            BigDecimal sumaSubtotales = facturas.stream()
                .map(Factura::getSubtotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sumaSubtotales.compareTo(d.getTotalVentasGravadas()) > 0) {
                BigDecimal diferencia = sumaSubtotales.subtract(d.getTotalVentasGravadas());
                String detalle = "Ventas facturadas Bs %s > declaradas Bs %s".formatted(
                    sumaSubtotales, d.getTotalVentasGravadas());
                if (crearOReconocer(ReglaInconsistencia.DEBITO_INCONSISTENTE, contribuyenteId, impuestoId,
                    d.getAnio(), d.getNumeroPeriodo(), SeveridadAlerta.MEDIA, diferencia, detalle)) {
                    creadas++;
                } else {
                    existentes++;
                }
            }

            if (d.getCreditoFiscal() != null && d.getCreditoFiscal().signum() > 0) {
                List<CompraFactura> respaldos = compraFacturaRepository
                    .findByContribuyenteIdAndPeriodoAnioAndPeriodoMesAndEstado(
                        contribuyenteId, d.getAnio(), d.getNumeroPeriodo(), EstadoCompraFactura.DECLARADA);
                if (respaldos.isEmpty()) {
                    String detalle = "Credito fiscal declarado Bs %s sin compras declaradas del periodo".formatted(
                        d.getCreditoFiscal());
                    if (crearOReconocer(ReglaInconsistencia.CREDITO_SIN_RESPALDO, contribuyenteId, impuestoId,
                        d.getAnio(), d.getNumeroPeriodo(), SeveridadAlerta.ALTA, d.getCreditoFiscal(), detalle)) {
                        creadas++;
                    } else {
                        existentes++;
                    }
                }
            }
        }

        List<Long> contribuyenteIds = ivasPresentadas.stream()
            .map(d -> d.getContribuyente().getId())
            .distinct()
            .toList();
        for (Long cid : contribuyenteIds) {
            List<Declaracion> declaraciones = declaracionRepository.findByContribuyenteIdAndTipoAndEstado(
                cid, TipoDeclaracion.IVA_MENSUAL, EstadoDeclaracion.PRESENTADA
            );
            declaraciones = declaraciones.stream()
                .sorted((a, b) -> {
                    int cmp = Short.compare(b.getAnio(), a.getAnio());
                    return cmp != 0 ? cmp : Short.compare(b.getNumeroPeriodo(), a.getNumeroPeriodo());
                })
                .toList();
            int ceros = 0;
            Declaracion ultimaCero = null;
            for (Declaracion d : declaraciones) {
                if (d.getImpuestoDeterminado() != null && d.getImpuestoDeterminado().signum() == 0) {
                    ceros++;
                    if (ultimaCero == null) ultimaCero = d;
                } else {
                    break;
                }
            }
            if (ceros >= MIN_CEROS_CONSECUTIVOS && ultimaCero != null) {
                evaluados++;
                String detalle = "%d declaraciones IVA consecutivas con impuesto determinado en cero".formatted(ceros);
                if (crearOReconocer(ReglaInconsistencia.CEROS_CONSECUTIVOS, cid, iva.getId(),
                    ultimaCero.getAnio(), ultimaCero.getNumeroPeriodo(),
                    SeveridadAlerta.BAJA, BigDecimal.ZERO, detalle)) {
                    creadas++;
                } else {
                    existentes++;
                }
            }
        }

        return new MotorResultadoResponse(creadas, existentes, evaluados);
    }

    private boolean crearOReconocer(ReglaInconsistencia regla, Long contribuyenteId, Long impuestoId,
                                    Short anio, Short periodo, SeveridadAlerta severidad,
                                    BigDecimal diferencia, String detalle) {
        Optional<AlertaInconsistencia> existente = alertaRepository
            .findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndReglaAndEstado(
                contribuyenteId, impuestoId, anio, periodo, regla, EstadoAlerta.ABIERTA);
        if (existente.isPresent()) {
            return false;
        }
        AlertaInconsistencia a = new AlertaInconsistencia();
        a.setRegla(regla);
        a.setContribuyente(em.getReference(com.tributario.grupo10.modules.contribuyente.entity.Contribuyente.class, contribuyenteId));
        a.setImpuesto(em.getReference(Impuesto.class, impuestoId));
        a.setAnio(anio);
        a.setNumeroPeriodo(periodo);
        a.setSeveridad(severidad);
        a.setDiferencia(diferencia);
        a.setDetalle(detalle);
        a.setEstado(EstadoAlerta.ABIERTA);
        alertaRepository.save(a);
        return true;
    }
}
