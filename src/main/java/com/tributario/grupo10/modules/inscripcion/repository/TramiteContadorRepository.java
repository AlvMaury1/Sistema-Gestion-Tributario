package com.tributario.grupo10.modules.inscripcion.repository;

import com.tributario.grupo10.modules.inscripcion.entity.TramiteContador;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface TramiteContadorRepository extends JpaRepository<TramiteContador, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TramiteContador> findByAnio(Integer anio);
}
