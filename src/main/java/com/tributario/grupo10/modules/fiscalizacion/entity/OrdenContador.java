package com.tributario.grupo10.modules.fiscalizacion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orden_contador")
@Getter
@Setter
@NoArgsConstructor
public class OrdenContador {

    @Id
    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero = 0L;
}
