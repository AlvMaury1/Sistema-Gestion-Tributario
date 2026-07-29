package com.tributario.grupo10.shared.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    @Query("""
        select a from Auditoria a
        where (:username is null or lower(a.username) like lower(concat('%', :username, '%')))
          and (:entidad is null or a.entidad = :entidad)
          and (:accion is null or a.accion = :accion)
          and (:desde is null or a.fecha >= :desde)
          and (:hasta is null or a.fecha <= :hasta)
        order by a.fecha desc
        """)
    Page<Auditoria> buscar(@Param("username") String username,
                           @Param("entidad") String entidad,
                           @Param("accion") AccionAuditoria accion,
                           @Param("desde") LocalDateTime desde,
                           @Param("hasta") LocalDateTime hasta,
                           Pageable pageable);
}
