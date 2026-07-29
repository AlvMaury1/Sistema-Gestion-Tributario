package com.tributario.grupo10.shared.exception;

public class PeriodoYaConsolidadoException extends AppException {

    private final Long periodoObligacionId;

    public PeriodoYaConsolidadoException(String mensaje, Long periodoObligacionId) {
        super(mensaje);
        this.periodoObligacionId = periodoObligacionId;
    }

    public Long getPeriodoObligacionId() {
        return periodoObligacionId;
    }
}
