package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ContribuyenteRepository extends JpaRepository<Contribuyente, Long>,
                                                 JpaSpecificationExecutor<Contribuyente> {

    Optional<Contribuyente> findByNit(String nit);

    boolean existsByNit(String nit);
}
