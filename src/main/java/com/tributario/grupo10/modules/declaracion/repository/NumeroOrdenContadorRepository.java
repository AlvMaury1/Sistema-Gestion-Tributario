package com.tributario.grupo10.modules.declaracion.repository;

import com.tributario.grupo10.modules.declaracion.entity.NumeroOrdenContador;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface NumeroOrdenContadorRepository extends JpaRepository<NumeroOrdenContador, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<NumeroOrdenContador> findByAnio(int anio);
}
