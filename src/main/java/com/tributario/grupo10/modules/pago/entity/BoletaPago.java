package com.tributario.grupo10.modules.pago.entity;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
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
import java.time.LocalDateTime;

@Entity
@Table(
    name = "boleta_pago",
    uniqueConstraints = @UniqueConstraint(name = "ux_boleta_numero", columnNames = {"numero_boleta"}),
    indexes = {
        @Index(name = "ix_boleta_contribuyente", columnList = "contribuyente_id"),
        @Index(name = "ix_boleta_estado",        columnList = "estado"),
        @Index(name = "ix_boleta_declaracion",   columnList = "declaracion_id"),
        @Index(name = "ix_boleta_vencimiento",   columnList = "fecha_vencimiento")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class BoletaPago extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_boleta", nullable = false, unique = true, length = 30)
    private String numeroBoleta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declaracion_id")
    private Declaracion declaracion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_boleta", nullable = false, length = 20)
    private TipoBoleta tipoBoleta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impuesto_id", nullable = false)
    private Impuesto impuesto;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "numero_periodo", nullable = false)
    private Short numeroPeriodo;

    @Column(name = "importe_principal", nullable = false, precision = 14, scale = 2)
    private BigDecimal importePrincipal = BigDecimal.ZERO;

    @Column(name = "importe_intereses", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeIntereses = BigDecimal.ZERO;

    @Column(name = "importe_multas", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeMultas = BigDecimal.ZERO;

    @Column(name = "importe_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal importeTotal = BigDecimal.ZERO;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoBoleta estado = EstadoBoleta.PENDIENTE;

    @Column(name = "ufv_vencimiento", precision = 12, scale = 5)
    private BigDecimal ufvVencimiento;

    @Column(name = "ufv_pago", precision = 12, scale = 5)
    private BigDecimal ufvPago;

    @Column(name = "dias_mora", nullable = false)
    private Short diasMora = 0;

    @Column(name = "qr_data", length = 500)
    private String qrData;
}
