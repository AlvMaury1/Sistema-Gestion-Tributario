package com.tributario.grupo10.modules.facturacion.entity;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.shared.audit.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "factura",
    uniqueConstraints = {
        @UniqueConstraint(name = "ux_factura_pv_numero", columnNames = {"punto_venta_id", "numero"}),
        @UniqueConstraint(name = "ux_factura_cuf",       columnNames = {"cuf"})
    },
    indexes = {
        @Index(name = "ix_factura_periodo", columnList = "contribuyente_id, periodo_anio, periodo_mes"),
        @Index(name = "ix_factura_cuf",     columnList = "cuf"),
        @Index(name = "ix_factura_estado",  columnList = "estado")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Factura extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "punto_venta_id", nullable = false)
    private PuntoVenta puntoVenta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autorizacion_id", nullable = false)
    private AutorizacionFacturacion autorizacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoFactura tipo = TipoFactura.COMPRA_VENTA;

    @Column(name = "numero", nullable = false)
    private Long numero;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "periodo_anio", nullable = false)
    private Short periodoAnio;

    @Column(name = "periodo_mes", nullable = false)
    private Short periodoMes;

    @Column(name = "receptor_nit", nullable = false, length = 15)
    private String receptorNit;

    @Column(name = "receptor_razon_social", nullable = false, length = 200)
    private String receptorRazonSocial;

    @Column(name = "receptor_documento", length = 30)
    private String receptorDocumento;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda = "BOB";

    @Column(name = "tipo_cambio", nullable = false, precision = 10, scale = 4)
    private BigDecimal tipoCambio = new BigDecimal("1.0000");

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "descuento", nullable = false, precision = 14, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = "importe_base_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeBaseIva;

    @Column(name = "importe_exento", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeExento = BigDecimal.ZERO;

    @Column(name = "importe_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeIva;

    @Column(name = "total", nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(name = "cuf", nullable = false, unique = true, length = 80)
    private String cuf;

    @Column(name = "qr_url", nullable = false, length = 300)
    private String qrUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoFactura estado = EstadoFactura.VIGENTE;

    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;

    @Column(name = "motivo_anulacion", length = 250)
    private String motivoAnulacion;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetalleFactura> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleFactura detalle) {
        detalle.setFactura(this);
        this.detalles.add(detalle);
    }
}
