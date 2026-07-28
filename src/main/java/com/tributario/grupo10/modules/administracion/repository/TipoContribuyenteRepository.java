package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoContribuyenteRepository extends JpaRepository<TipoContribuyente, Long> {

    Optional<TipoContribuyente> findByCodigo(String codigo);
}
