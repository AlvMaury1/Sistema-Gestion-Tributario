package com.tributario.grupo10.modules.administracion.repository;

import com.tributario.grupo10.modules.administracion.entity.CalendarioVencimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CalendarioVencimientoRepository extends JpaRepository<CalendarioVencimiento, Long> {

    Optional<CalendarioVencimiento> findByImpuestoIdAndAnioAndNumeroPeriodoAndDigitoNit(
        Long impuestoId, Short anio, Short numeroPeriodo, Short digitoNit
    );

    List<CalendarioVencimiento> findByImpuestoIdAndAnioOrderByNumeroPeriodoAscDigitoNitAsc(
        Long impuestoId, Short anio
    );

    List<CalendarioVencimiento> findByImpuestoIdAndAnioAndNumeroPeriodoOrderByDigitoNitAsc(
        Long impuestoId, Short anio, Short numeroPeriodo
    );
}
