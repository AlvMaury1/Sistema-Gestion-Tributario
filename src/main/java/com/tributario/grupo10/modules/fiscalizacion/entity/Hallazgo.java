package com.tributario.grupo10.modules.fiscalizacion.entity;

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

@Entity
@Table(
    name = "hallazgo",
    indexes = @Index(name = "ix_hallazgo_orden", columnList = "orden_id")
)
@Getter
@Setter
@NoArgsConstructor
public class Hallazgo extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id", nullable = false)
    private OrdenVerificacion orden;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_hallazgo", nullable = false, length = 30)
    private TipoHallazgo tipoHallazgo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "text")
    private String descripcion;

    @Column(name = "monto_sugerido", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoSugerido = BigDecimal.ZERO;

    @Column(name = "referencia_declaracion_id")
    private Long referenciaDeclaracionId;

    @Column(name = "referencia_factura_id")
    private Long referenciaFacturaId;
}
