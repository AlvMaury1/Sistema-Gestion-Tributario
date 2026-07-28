package com.tributario.grupo10.modules.administracion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(
    name = "feriado",
    uniqueConstraints = @UniqueConstraint(
        name = "feriado_fecha_ambito_key",
        columnNames = {"fecha", "ambito"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class Feriado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "descripcion", nullable = false, length = 150)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "ambito", nullable = false, length = 20)
    private AmbitoFeriado ambito = AmbitoFeriado.NACIONAL;
}
