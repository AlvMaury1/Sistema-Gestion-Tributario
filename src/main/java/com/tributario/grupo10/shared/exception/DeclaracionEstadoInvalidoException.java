package com.tributario.grupo10.shared.exception;

public class DeclaracionEstadoInvalidoException extends AppException {

    private final String estadoActual;
    private final String estadoRequerido;

    public DeclaracionEstadoInvalidoException(String mensaje, String estadoActual, String estadoRequerido) {
        super(mensaje);
        this.estadoActual = estadoActual;
        this.estadoRequerido = estadoRequerido;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public String getEstadoRequerido() {
        return estadoRequerido;
    }
}
