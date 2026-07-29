package com.tributario.grupo10.modules.declaracion.entity;

import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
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
    name = "declaracion_detalle_compra",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_dd_compra",
        columnNames = {"declaracion_id", "compra_factura_id"}
    ),
    indexes = @Index(name = "ix_dd_compra_factura", columnList = "compra_factura_id")
)
@Getter
@Setter
@NoArgsConstructor
public class DeclaracionDetalleCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "declaracion_id", nullable = false)
    private Declaracion declaracion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compra_factura_id", nullable = false)
    private CompraFactura compraFactura;
}
