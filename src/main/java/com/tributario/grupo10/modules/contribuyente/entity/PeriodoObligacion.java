package com.tributario.grupo10.modules.contribuyente.entity;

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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "periodo_obligacion",
    uniqueConstraints = @UniqueConstraint(
        name = "periodo_obligacion_unico",
        columnNames = {"obligacion_id", "anio", "numero_periodo"}
    ),
    indexes = {
        @Index(name = "ix_periodo_estado",      columnList = "estado"),
        @Index(name = "ix_periodo_vencimiento", columnList = "fecha_vencimiento")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class PeriodoObligacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obligacion_id", nullable = false)
    private Obligacion obligacion;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "numero_periodo", nullable = false)
    private Short numeroPeriodo;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPeriodo estado = EstadoPeriodo.PENDIENTE;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion = LocalDateTime.now();
}
