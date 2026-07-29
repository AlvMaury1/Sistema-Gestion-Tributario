package com.tributario.grupo10.modules.inscripcion.entity;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "solicitud_actividad",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_solicitud_actividad",
        columnNames = {"solicitud_id", "actividad_economica_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class SolicitudActividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudInscripcion solicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actividad_economica_id", nullable = false)
    private ActividadEconomica actividad;

    @Column(name = "es_principal", nullable = false)
    private boolean esPrincipal = false;
}
