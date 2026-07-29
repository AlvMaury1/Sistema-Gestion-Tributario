package com.tributario.grupo10.modules.inscripcion.util;

import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.shared.enums.TipoPersona;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;

public final class NitGenerator {

    private static final int CORRELATIVO_MIN = 1;
    private static final int CORRELATIVO_MAX = 9;

    private NitGenerator() {
        throw new AssertionError("Clase utilitaria: no debe instanciarse");
    }

    public static String sugerirNit(String numeroDocumento,
                                    TipoPersona tipoPersona,
                                    ContribuyenteRepository contribuyenteRepository) {
        if (numeroDocumento == null || numeroDocumento.isBlank()) {
            throw new ReglaNegocioException("Numero de documento requerido para sugerir NIT");
        }
        if (tipoPersona == null) {
            throw new ReglaNegocioException("Tipo de persona requerido para sugerir NIT");
        }
        String docLimpio = numeroDocumento.trim();
        String prefijo = prefijoParaTipoPersona(tipoPersona);

        for (int correlativo = CORRELATIVO_MIN; correlativo <= CORRELATIVO_MAX; correlativo++) {
            String candidato = docLimpio + prefijo + correlativo;
            if (!contribuyenteRepository.existsByNit(candidato)) {
                return candidato;
            }
        }
        throw new ConflictoRecursoException(
            "NIT no puede generarse automaticamente, ingreselo manualmente"
        ).con("numeroDocumento", docLimpio).con("prefijoTipo", prefijo);
    }

    public static String prefijoParaTipoPersona(TipoPersona tipoPersona) {
        return switch (tipoPersona) {
            case NATURAL -> "01";
            case JURIDICA, EMPRESA_UNIPERSONAL -> "02";
        };
    }
}
