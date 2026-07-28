package com.tributario.grupo10.shared.exception;

public class RecursoNoEncontradoException extends AppException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static RecursoNoEncontradoException de(String recurso, Object identificador) {
        return new RecursoNoEncontradoException(
            "%s con identificador %s no existe".formatted(recurso, identificador)
        );
    }
}
