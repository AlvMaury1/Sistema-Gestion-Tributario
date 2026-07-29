package com.tributario.grupo10.modules.fiscalizacion.repository;

import com.tributario.grupo10.modules.fiscalizacion.entity.OrdenContador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrdenContadorRepository extends JpaRepository<OrdenContador, Integer> {

    Optional<OrdenContador> findByAnio(Integer anio);
}
