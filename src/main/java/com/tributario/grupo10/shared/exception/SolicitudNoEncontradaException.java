package com.tributario.grupo10.shared.exception;

public class SolicitudNoEncontradaException extends AppException {

    public SolicitudNoEncontradaException(String mensaje) {
        super(mensaje);
    }

    public static SolicitudNoEncontradaException porNumeroTramite(String numeroTramite) {
        return new SolicitudNoEncontradaException(
            "No existe solicitud de inscripcion con numero de tramite %s".formatted(numeroTramite)
        );
    }

    public static SolicitudNoEncontradaException porId(Long id) {
        return new SolicitudNoEncontradaException(
            "No existe solicitud de inscripcion con identificador %s".formatted(id)
        );
    }
}
