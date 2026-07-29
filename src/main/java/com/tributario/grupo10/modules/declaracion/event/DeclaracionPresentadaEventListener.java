package com.tributario.grupo10.modules.declaracion.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DeclaracionPresentadaEventListener {

    @EventListener
    public void alPresentarse(DeclaracionPresentadaEvent evento) {
        log.info("Declaracion presentada: id={} contribuyente={} tipo={} periodo={}/{} orden={} determinado={}",
            evento.declaracionId(),
            evento.contribuyenteId(),
            evento.tipo(),
            evento.anio(),
            evento.numeroPeriodo(),
            evento.numeroOrden(),
            evento.impuestoDeterminado());
    }
}
