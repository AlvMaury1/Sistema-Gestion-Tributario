package com.tributario.grupo10.modules.contribuyente.repository;

import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

public final class ContribuyenteSpecifications {

    private ContribuyenteSpecifications() {}

    public static Specification<Contribuyente> filtrar(String nit,
                                                      String denominacion,
                                                      Long regimenId,
                                                      Long categoriaId,
                                                      EstadoContribuyente estado,
                                                      Boolean incluirEliminados,
                                                      Boolean sinUsuario) {
        return (root, query, cb) -> {
            var predicados = cb.conjunction();

            if (nit != null && !nit.isBlank()) {
                predicados = cb.and(predicados, cb.like(root.get("nit"), nit.trim() + "%"));
            }
            if (denominacion != null && !denominacion.isBlank()) {
                predicados = cb.and(predicados,
                    cb.like(cb.lower(root.get("denominacion")),
                            "%" + denominacion.trim().toLowerCase() + "%"));
            }
            if (regimenId != null) {
                predicados = cb.and(predicados, cb.equal(root.get("regimen").get("id"), regimenId));
            }
            if (categoriaId != null) {
                predicados = cb.and(predicados, cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (estado != null) {
                predicados = cb.and(predicados, cb.equal(root.get("estado"), estado));
            }
            if (incluirEliminados == null || !incluirEliminados) {
                predicados = cb.and(predicados, cb.isFalse(root.get("deleted")));
            }
            if (sinUsuario != null && sinUsuario) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<Usuario> usuarioRoot = sub.from(Usuario.class);
                sub.select(usuarioRoot.get("contribuyente").get("id"))
                    .where(cb.and(
                        cb.isNotNull(usuarioRoot.get("contribuyente")),
                        cb.isFalse(usuarioRoot.get("deleted"))
                    ));
                predicados = cb.and(predicados, cb.not(root.get("id").in(sub)));
            }
            return predicados;
        };
    }
}
