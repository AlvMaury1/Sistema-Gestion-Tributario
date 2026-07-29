package com.tributario.grupo10.modules.pago.mapper;

import com.tributario.grupo10.modules.pago.dto.response.BoletaResponse;
import com.tributario.grupo10.modules.pago.dto.response.BoletaSummary;
import com.tributario.grupo10.modules.pago.dto.response.PagoResponse;
import com.tributario.grupo10.modules.pago.entity.BoletaPago;
import com.tributario.grupo10.modules.pago.entity.Pago;
import org.springframework.stereotype.Component;

@Component
public class BoletaPagoMapper {

    public BoletaResponse toResponse(BoletaPago b) {
        return new BoletaResponse(
            b.getId(),
            b.getNumeroBoleta(),
            b.getContribuyente().getId(),
            b.getContribuyente().getNit(),
            b.getContribuyente().getDenominacion(),
            b.getDeclaracion() == null ? null : b.getDeclaracion().getId(),
            b.getTipoBoleta(),
            b.getImpuesto().getId(),
            b.getImpuesto().getCodigo(),
            b.getAnio(),
            b.getNumeroPeriodo(),
            b.getImportePrincipal(),
            b.getImporteIntereses(),
            b.getImporteMultas(),
            b.getImporteTotal(),
            b.getFechaVencimiento(),
            b.getFechaGeneracion(),
            b.getEstado(),
            b.getUfvVencimiento(),
            b.getUfvPago(),
            b.getDiasMora(),
            b.getQrData()
        );
    }

    public BoletaSummary toSummary(BoletaPago b) {
        return new BoletaSummary(
            b.getId(),
            b.getNumeroBoleta(),
            b.getContribuyente().getId(),
            b.getContribuyente().getNit(),
            b.getTipoBoleta(),
            b.getImpuesto().getCodigo(),
            b.getAnio(),
            b.getNumeroPeriodo(),
            b.getImporteTotal(),
            b.getFechaVencimiento(),
            b.getEstado()
        );
    }

    public PagoResponse toPagoResponse(Pago p) {
        return new PagoResponse(
            p.getId(),
            p.getBoleta().getId(),
            p.getBoleta().getNumeroBoleta(),
            p.getFechaPago(),
            p.getMetodoPago(),
            p.getReferencia(),
            p.getImporte(),
            p.getProcesadoPor() == null ? null : p.getProcesadoPor().getId()
        );
    }
}
