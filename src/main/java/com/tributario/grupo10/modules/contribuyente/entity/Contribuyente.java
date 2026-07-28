package com.tributario.grupo10.modules.contribuyente.entity;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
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

import java.time.LocalDate;

@Entity
@Table(
    name = "contribuyente",
    indexes = {
        @Index(name = "ix_contribuyente_regimen",   columnList = "regimen_id"),
        @Index(name = "ix_contribuyente_categoria", columnList = "categoria_id"),
        @Index(name = "ix_contribuyente_estado",    columnList = "estado"),
        @Index(name = "ix_contribuyente_deleted",   columnList = "deleted")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Contribuyente extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nit", nullable = false, unique = true, length = 15)
    private String nit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_contribuyente_id", nullable = false)
    private TipoContribuyente tipoContribuyente;

    @Column(name = "denominacion", nullable = false, length = 200)
    private String denominacion;

    @Column(name = "razon_social", length = 200)
    private String razonSocial;

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "apellido_paterno", length = 100)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", length = 100)
    private String apellidoMaterno;

    @Column(name = "domicilio_fiscal", nullable = false, length = 250)
    private String domicilioFiscal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actividad_economica_id", nullable = false)
    private ActividadEconomica actividadEconomica;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regimen_id", nullable = false)
    private RegimenTributario regimen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaContribuyente categoria;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @Column(name = "fecha_inicio_actividades", nullable = false)
    private LocalDate fechaInicioActividades;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoContribuyente estado = EstadoContribuyente.ACTIVO;

    @Column(name = "fecha_efecto_estado", nullable = false)
    private LocalDate fechaEfectoEstado;
}
