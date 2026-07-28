package com.tributario.grupo10.modules.administracion.dto.auth;

public record AuthResponse(
    String token,
    String tipo,
    long expiraEnMinutos,
    UsuarioAutenticadoResponse usuario
) {
    public static AuthResponse de(String token, long expiraEnMinutos, UsuarioAutenticadoResponse usuario) {
        return new AuthResponse(token, "Bearer", expiraEnMinutos, usuario);
    }
}
