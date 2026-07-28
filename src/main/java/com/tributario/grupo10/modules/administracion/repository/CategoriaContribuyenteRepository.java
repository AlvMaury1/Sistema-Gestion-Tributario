package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaContribuyenteRepository extends JpaRepository<CategoriaContribuyente, Long> {

    Optional<CategoriaContribuyente> findByCodigo(String codigo);
}
