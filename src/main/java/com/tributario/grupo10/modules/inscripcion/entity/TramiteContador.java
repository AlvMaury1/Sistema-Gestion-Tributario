package com.tributario.grupo10.modules.inscripcion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Contador persistente por anio para generar numeros de tramite correlativos
 * (SOL-YYYY-NNNNNN). Se usa con SELECT ... FOR UPDATE dentro de la misma
 * transaccion que crea la SolicitudInscripcion para garantizar atomicidad.
 * Alternativa portable a un SEQUENCE Postgres (H2 no soporta identicamente).
 */
@Entity
@Table(name = "tramite_contador")
@Getter
@Setter
@NoArgsConstructor
public class TramiteContador {

    @Id
    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero = 0L;
}
