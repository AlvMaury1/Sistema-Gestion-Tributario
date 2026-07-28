package com.tributario.grupo10.modules.administracion.dto.auth;

public record UsuarioAutenticadoResponse(
    Long id,
    String username,
    String nombreCompleto,
    String email,
    String rol,
    Long contribuyenteId
) {}
