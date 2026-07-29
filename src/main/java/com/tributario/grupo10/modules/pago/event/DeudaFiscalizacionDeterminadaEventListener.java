package com.tributario.grupo10.modules.pago.event;

import com.tributario.grupo10.modules.fiscalizacion.event.DeudaFiscalizacionDeterminadaEvent;
import com.tributario.grupo10.modules.pago.service.BoletaPagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeudaFiscalizacionDeterminadaEventListener {

    private final BoletaPagoService boletaPagoService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alCerrarConDeuda(DeudaFiscalizacionDeterminadaEvent evento) {
        log.info("Fiscalizacion cerrada con deuda: ov={} contribuyente={} monto={}",
            evento.ordenId(), evento.contribuyenteId(), evento.montoDeterminado());

        LocalDate fechaVencimientoOriginal = LocalDate.of(
            evento.alcanceAnio().intValue(),
            evento.alcancePeriodoHasta().intValue(),
            1
        ).plusMonths(1);

        boletaPagoService.generarBoletaFiscalizacion(
            evento.ordenId(),
            evento.contribuyenteId(),
            evento.alcanceImpuestoId(),
            evento.alcanceAnio(),
            evento.alcancePeriodoHasta(),
            evento.montoDeterminado(),
            fechaVencimientoOriginal
        );
    }
}
