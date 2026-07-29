package com.tributario.grupo10.modules.fiscalizacion.entity;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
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
import java.time.LocalDateTime;

@Entity
@Table(
    name = "orden_verificacion",
    uniqueConstraints = @UniqueConstraint(name = "ux_ov_numero", columnNames = {"numero"}),
    indexes = {
        @Index(name = "ix_ov_fiscalizador",  columnList = "fiscalizador_id"),
        @Index(name = "ix_ov_contribuyente", columnList = "contribuyente_id"),
        @Index(name = "ix_ov_estado",        columnList = "estado")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class OrdenVerificacion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 30)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fiscalizador_id", nullable = false)
    private Usuario fiscalizador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alcance_impuesto_id", nullable = false)
    private Impuesto alcanceImpuesto;

    @Column(name = "alcance_periodo_desde", nullable = false)
    private Short alcancePeriodoDesde;

    @Column(name = "alcance_periodo_hasta", nullable = false)
    private Short alcancePeriodoHasta;

    @Column(name = "alcance_anio", nullable = false)
    private Short alcanceAnio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoOrdenVerificacion estado = EstadoOrdenVerificacion.EMITIDA;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "conclusion", columnDefinition = "text")
    private String conclusion;

    @Column(name = "monto_determinado", precision = 14, scale = 2)
    private BigDecimal montoDeterminado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alerta_origen_id")
    private AlertaInconsistencia alertaOrigen;
}
