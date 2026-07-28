package com.tributario.grupo10.modules.administracion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Entity
@Table(
    name = "calendario_vencimiento",
    uniqueConstraints = @UniqueConstraint(
        name = "calendario_unico",
        columnNames = {"impuesto_id", "anio", "numero_periodo", "digito_nit"}
    ),
    indexes = @Index(
        name = "ix_calendario_impuesto_periodo",
        columnList = "impuesto_id, anio, numero_periodo"
    )
)
@Getter
@Setter
@NoArgsConstructor
public class CalendarioVencimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impuesto_id", nullable = false)
    private Impuesto impuesto;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "numero_periodo", nullable = false)
    private Short numeroPeriodo;

    @Column(name = "digito_nit", nullable = false)
    private Short digitoNit;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;
}
