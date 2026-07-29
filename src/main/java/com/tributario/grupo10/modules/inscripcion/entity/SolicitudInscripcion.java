package com.tributario.grupo10.modules.inscripcion.entity;

import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.shared.audit.AuditableEntity;
import com.tributario.grupo10.shared.enums.CierreGestion;
import com.tributario.grupo10.shared.enums.GerenciaDistrital;
import com.tributario.grupo10.shared.enums.TipoDocumento;
import com.tributario.grupo10.shared.enums.TipoPersona;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "solicitud_inscripcion",
    indexes = {
        @Index(name = "ix_solicitud_estado",      columnList = "estado"),
        @Index(name = "ix_solicitud_nit",         columnList = "nit_solicitado"),
        @Index(name = "ix_solicitud_fecha",       columnList = "fecha_envio"),
        @Index(name = "ix_solicitud_tramite",     columnList = "numero_tramite", unique = true)
    }
)
@Getter
@Setter
@NoArgsConstructor
public class SolicitudInscripcion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_tramite", nullable = false, unique = true, length = 30)
    private String numeroTramite;

    @Column(name = "nit_solicitado", length = 15)
    private String nitSolicitado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_persona", nullable = false, length = 30)
    private TipoPersona tipoPersona;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", length = 20)
    private TipoDocumento tipoDocumento;

    @Column(name = "numero_documento", length = 20)
    private String numeroDocumento;

    @Column(name = "complemento_ci", length = 3)
    private String complementoCi;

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

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regimen_id")
    private RegimenTributario regimen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private CategoriaContribuyente categoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "cierre_gestion", length = 20)
    private CierreGestion cierreGestion;

    @Enumerated(EnumType.STRING)
    @Column(name = "gerencia_distrital", length = 30)
    private GerenciaDistrital gerenciaDistrital;

    @Column(name = "fecha_inicio_actividades", nullable = false)
    private LocalDate fechaInicioActividades;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    @Column(name = "observaciones", length = 2000)
    private String observaciones;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio = LocalDateTime.now();

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resuelto_por")
    private Usuario resueltoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contribuyente_generado_id")
    private Contribuyente contribuyenteGenerado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_generado_id")
    private Usuario usuarioGenerado;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SolicitudActividad> actividades = new ArrayList<>();

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SolicitudDocumento> documentos = new ArrayList<>();

    public void agregarActividad(SolicitudActividad actividad) {
        actividad.setSolicitud(this);
        this.actividades.add(actividad);
    }

    public void agregarDocumento(SolicitudDocumento documento) {
        documento.setSolicitud(this);
        this.documentos.add(documento);
    }
}
