package com.tributario.grupo10.shared.dto;

import java.time.Instant;
import java.util.Map;

public record ApiError(
    int status,
    String titulo,
    String detalle,
    Instant timestamp,
    Map<String, Object> propiedades
) {
    public static ApiError de(int status, String titulo, String detalle) {
        return new ApiError(status, titulo, detalle, Instant.now(), Map.of());
    }

    public static ApiError de(int status, String titulo, String detalle, Map<String, Object> propiedades) {
        return new ApiError(status, titulo, detalle, Instant.now(), propiedades);
    }
}
