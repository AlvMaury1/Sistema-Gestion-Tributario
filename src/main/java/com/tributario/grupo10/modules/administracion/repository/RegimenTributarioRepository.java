package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegimenTributarioRepository extends JpaRepository<RegimenTributario, Long> {

    Optional<RegimenTributario> findByCodigo(String codigo);

    List<RegimenTributario> findByActivoTrue();
}
