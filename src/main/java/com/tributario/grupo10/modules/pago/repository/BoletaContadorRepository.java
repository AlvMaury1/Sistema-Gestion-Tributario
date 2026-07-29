package com.tributario.grupo10.modules.pago.repository;

import com.tributario.grupo10.modules.pago.entity.BoletaContador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BoletaContadorRepository extends JpaRepository<BoletaContador, Integer> {

    Optional<BoletaContador> findByAnio(Integer anio);
}
