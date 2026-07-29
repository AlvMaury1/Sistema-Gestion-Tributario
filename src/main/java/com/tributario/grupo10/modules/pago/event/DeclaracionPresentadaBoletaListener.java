package com.tributario.grupo10.modules.pago.event;

import com.tributario.grupo10.modules.declaracion.event.DeclaracionPresentadaEvent;
import com.tributario.grupo10.modules.pago.service.BoletaPagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeclaracionPresentadaBoletaListener {

    private final BoletaPagoService boletaPagoService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alPresentarse(DeclaracionPresentadaEvent evento) {
        BigDecimal determinado = evento.impuestoDeterminado();
        if (determinado != null && determinado.signum() > 0) {
            log.info("Generando boleta para declaracion presentada id={} monto={}",
                evento.declaracionId(), determinado);
            boletaPagoService.generarDesdeDeclaracion(evento.declaracionId());
        }
    }
}
