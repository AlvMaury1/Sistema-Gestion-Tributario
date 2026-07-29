package com.tributario.grupo10.modules.fiscalizacion.entity;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "alerta_inconsistencia",
    indexes = {
        @Index(name = "ix_alerta_contribuyente", columnList = "contribuyente_id"),
        @Index(name = "ix_alerta_regla",         columnList = "regla"),
        @Index(name = "ix_alerta_estado",        columnList = "estado"),
        @Index(name = "ix_alerta_severidad",     columnList = "severidad"),
        @Index(name = "ix_alerta_deteccion",     columnList = "fecha_deteccion")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class AlertaInconsistencia extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "regla", nullable = false, length = 30)
    private ReglaInconsistencia regla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impuesto_id", nullable = false)
    private Impuesto impuesto;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "numero_periodo", nullable = false)
    private Short numeroPeriodo;

    @Enumerated(EnumType.STRING)
    @Column(name = "severidad", nullable = false, length = 10)
    private SeveridadAlerta severidad;

    @Column(name = "diferencia", precision = 14, scale = 2)
    private BigDecimal diferencia;

    @Column(name = "detalle", columnDefinition = "text")
    private String detalle;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoAlerta estado = EstadoAlerta.ABIERTA;

    @Column(name = "fecha_deteccion", nullable = false)
    private LocalDateTime fechaDeteccion = LocalDateTime.now();

    @Column(name = "notas", columnDefinition = "text")
    private String notas;
}
