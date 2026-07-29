package com.tributario.grupo10.modules.pago.repository;

import com.tributario.grupo10.modules.pago.entity.BoletaPago;
import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.TipoBoleta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoletaPagoRepository extends JpaRepository<BoletaPago, Long> {

    Page<BoletaPago> findByContribuyenteId(Long contribuyenteId, Pageable pageable);

    Page<BoletaPago> findByEstado(EstadoBoleta estado, Pageable pageable);

    Optional<BoletaPago> findByDeclaracionIdAndTipoBoleta(Long declaracionId, TipoBoleta tipo);

    List<BoletaPago> findByEstadoIn(List<EstadoBoleta> estados);

    @Query("""
        select b from BoletaPago b
        where (:contribuyenteId is null or b.contribuyente.id = :contribuyenteId)
          and (:estado is null or b.estado = :estado)
          and (:tipo is null or b.tipoBoleta = :tipo)
        """)
    Page<BoletaPago> buscar(@Param("contribuyenteId") Long contribuyenteId,
                            @Param("estado") EstadoBoleta estado,
                            @Param("tipo") TipoBoleta tipo,
                            Pageable pageable);
}
