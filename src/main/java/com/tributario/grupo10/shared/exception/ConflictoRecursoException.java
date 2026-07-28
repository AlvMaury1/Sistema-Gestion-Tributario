package com.tributario.grupo10.shared.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class ConflictoRecursoException extends AppException {

    private final Map<String, Object> propiedades = new LinkedHashMap<>();

    public ConflictoRecursoException(String mensaje) {
        super(mensaje);
    }

    public ConflictoRecursoException con(String clave, Object valor) {
        propiedades.put(clave, valor);
        return this;
    }

    public Map<String, Object> getPropiedades() {
        return propiedades;
    }
}
