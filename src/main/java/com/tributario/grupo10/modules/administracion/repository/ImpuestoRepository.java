package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ImpuestoRepository extends JpaRepository<Impuesto, Long> {

    Optional<Impuesto> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}
