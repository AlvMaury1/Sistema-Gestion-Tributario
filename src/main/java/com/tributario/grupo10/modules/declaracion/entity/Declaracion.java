package com.tributario.grupo10.modules.declaracion.entity;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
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
import java.time.LocalDateTime;

@Entity
@Table(
    name = "declaracion",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_declaracion_numero_orden",
        columnNames = {"numero_orden"}
    ),
    indexes = {
        @Index(name = "ix_declaracion_estado",     columnList = "estado"),
        @Index(name = "ix_declaracion_fecha",      columnList = "fecha_presentacion"),
        @Index(name = "ix_declaracion_tipo",       columnList = "tipo"),
        @Index(name = "ix_declaracion_contribuyente_periodo",
               columnList = "contribuyente_id, impuesto_id, anio, numero_periodo")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Declaracion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impuesto_id", nullable = false)
    private Impuesto impuesto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoDeclaracion tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodo_obligacion_id")
    private PeriodoObligacion periodoObligacion;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "numero_periodo", nullable = false)
    private Short numeroPeriodo;

    @Column(name = "numero_orden", nullable = false, unique = true, length = 30)
    private String numeroOrden;

    @Column(name = "formulario", nullable = false, length = 20)
    private String formulario;

    @Column(name = "total_ventas_gravadas", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVentasGravadas = BigDecimal.ZERO;

    @Column(name = "total_ventas_exentas", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVentasExentas = BigDecimal.ZERO;

    @Column(name = "total_compras_gravadas", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalComprasGravadas = BigDecimal.ZERO;

    @Column(name = "debito_fiscal", nullable = false, precision = 14, scale = 2)
    private BigDecimal debitoFiscal = BigDecimal.ZERO;

    @Column(name = "credito_fiscal", nullable = false, precision = 14, scale = 2)
    private BigDecimal creditoFiscal = BigDecimal.ZERO;

    @Column(name = "saldo_a_favor_anterior", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoAFavorAnterior = BigDecimal.ZERO;

    @Column(name = "impuesto_determinado", nullable = false, precision = 14, scale = 2)
    private BigDecimal impuestoDeterminado = BigDecimal.ZERO;

    @Column(name = "saldo_a_favor_periodo", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoAFavorPeriodo = BigDecimal.ZERO;

    @Column(name = "iue_compensable", precision = 14, scale = 2)
    private BigDecimal iueCompensable;

    @Column(name = "base_imponible", precision = 14, scale = 2)
    private BigDecimal baseImponible;

    @Column(name = "utilidad_contable", precision = 14, scale = 2)
    private BigDecimal utilidadContable;

    @Column(name = "utilidad_neta_imponible", precision = 14, scale = 2)
    private BigDecimal utilidadNetaImponible;

    @Column(name = "ingresos_brutos", precision = 14, scale = 2)
    private BigDecimal ingresosBrutos;

    @Column(name = "costos_gastos_deducibles", precision = 14, scale = 2)
    private BigDecimal costosGastosDeducibles;

    @Column(name = "ajustes_gastos_no_deducibles", precision = 14, scale = 2)
    private BigDecimal ajustesGastosNoDeducibles;

    @Column(name = "ajustes_ingresos_no_gravados", precision = 14, scale = 2)
    private BigDecimal ajustesIngresosNoGravados;

    @Column(name = "perdidas_compensables", precision = 14, scale = 2)
    private BigDecimal perdidasCompensables;

    @Column(name = "alicuota_aplicada", nullable = false, precision = 5, scale = 2)
    private BigDecimal alicuotaAplicada;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoDeclaracion estado = EstadoDeclaracion.BORRADOR;

    @Column(name = "fecha_presentacion")
    private LocalDateTime fechaPresentacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declaracion_rectifica_id")
    private Declaracion declaracionRectifica;
}
