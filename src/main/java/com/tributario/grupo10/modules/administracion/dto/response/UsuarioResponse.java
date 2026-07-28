package com.tributario.grupo10.modules.administracion.dto.response;

import java.time.LocalDateTime;

public record UsuarioResponse(
    Long id,
    String username,
    String email,
    String nombreCompleto,
    String rolCodigo,
    String rolDescripcion,
    Long contribuyenteId,
    boolean activo,
    LocalDateTime ultimaSesion
) {}
