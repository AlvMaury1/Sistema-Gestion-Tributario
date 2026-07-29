package com.tributario.grupo10.shared.audit;

import java.time.LocalDateTime;

public record AuditoriaResponse(
    Long id,
    LocalDateTime fecha,
    Long usuarioId,
    String username,
    AccionAuditoria accion,
    String entidad,
    String entidadId,
    String valoresPrevios,
    String valoresNuevos,
    String ipOrigen
) {
    public static AuditoriaResponse desde(Auditoria a) {
        return new AuditoriaResponse(
            a.getId(),
            a.getFecha(),
            a.getUsuario() == null ? null : a.getUsuario().getId(),
            a.getUsername(),
            a.getAccion(),
            a.getEntidad(),
            a.getEntidadId(),
            a.getValoresPrevios(),
            a.getValoresNuevos(),
            a.getIpOrigen()
        );
    }
}
