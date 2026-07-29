package com.tributario.grupo10.modules.facturacion.entity;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.shared.audit.AuditableEntity;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "compra_factura",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_compra_unica",
        columnNames = {"contribuyente_id", "emisor_nit", "numero_factura"}
    ),
    indexes = @Index(
        name = "ix_compra_periodo",
        columnList = "contribuyente_id, periodo_anio, periodo_mes"
    )
)
@Getter
@Setter
@NoArgsConstructor
public class CompraFactura extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @Column(name = "emisor_nit", nullable = false, length = 15)
    private String emisorNit;

    @Column(name = "emisor_razon_social", nullable = false, length = 200)
    private String emisorRazonSocial;

    @Column(name = "numero_factura", nullable = false)
    private Long numeroFactura;

    @Column(name = "autorizacion_externa", length = 80)
    private String autorizacionExterna;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "periodo_anio", nullable = false)
    private Short periodoAnio;

    @Column(name = "periodo_mes", nullable = false)
    private Short periodoMes;

    @Column(name = "importe_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeTotal;

    @Column(name = "importe_exento", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeExento = BigDecimal.ZERO;

    @Column(name = "importe_base_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeBaseIva;

    @Column(name = "importe_iva", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeIva;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCompraFactura estado = EstadoCompraFactura.REGISTRADA;
}
