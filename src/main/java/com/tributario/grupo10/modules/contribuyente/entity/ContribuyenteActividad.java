package com.tributario.grupo10.modules.contribuyente.entity;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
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

@Entity
@Table(
    name = "contribuyente_actividad",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_contrib_actividad",
        columnNames = {"contribuyente_id", "actividad_economica_id"}
    ),
    indexes = @Index(name = "ix_ca_contribuyente", columnList = "contribuyente_id")
)
@Getter
@Setter
@NoArgsConstructor
public class ContribuyenteActividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contribuyente_id", nullable = false)
    private Contribuyente contribuyente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actividad_economica_id", nullable = false)
    private ActividadEconomica actividad;

    @Column(name = "es_principal", nullable = false)
    private boolean esPrincipal = false;
}
