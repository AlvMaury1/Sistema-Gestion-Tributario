package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActividadEconomicaRepository extends JpaRepository<ActividadEconomica, Long> {

    Optional<ActividadEconomica> findByCodigo(String codigo);

    List<ActividadEconomica> findByActivoTrue();
}
