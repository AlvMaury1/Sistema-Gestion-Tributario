package com.tributario.grupo10.modules.reporte.service;

import com.tributario.grupo10.modules.pago.entity.BoletaPago;
import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.repository.BoletaPagoRepository;
import com.tributario.grupo10.modules.pago.service.UfvService;
import com.tributario.grupo10.modules.pago.util.DeudaTributaria;
import com.tributario.grupo10.modules.pago.util.DeudaTributariaCalculator;
import com.tributario.grupo10.modules.reporte.dto.MorosidadFilaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteMorosidadService {

    private final BoletaPagoRepository boletaPagoRepository;
    private final DeudaTributariaCalculator calculator;
    private final UfvService ufvService;

    @Transactional(readOnly = true)
    public List<MorosidadFilaResponse> generar(LocalDate fechaCalculo, String taxCode, String categoriaCodigo) {
        LocalDate fecha = fechaCalculo == null ? LocalDate.now() : fechaCalculo;
        List<BoletaPago> boletas = boletaPagoRepository.findByEstadoIn(
            List.of(EstadoBoleta.PENDIENTE, EstadoBoleta.VENCIDA)
        );
        return boletas.stream()
            .filter(b -> taxCode == null || taxCode.equalsIgnoreCase(b.getImpuesto().getCodigo()))
            .filter(b -> categoriaCodigo == null
                || (b.getContribuyente().getCategoria() != null
                    && categoriaCodigo.equalsIgnoreCase(b.getContribuyente().getCategoria().getCodigo())))
            .map(b -> {
                DeudaTributaria d = calculator.calcular(
                    b.getImportePrincipal(),
                    b.getFechaVencimiento(),
                    fecha,
                    ufvService
                );
                return new MorosidadFilaResponse(
                    b.getId(),
                    b.getNumeroBoleta(),
                    b.getContribuyente().getId(),
                    b.getContribuyente().getNit(),
                    b.getContribuyente().getDenominacion(),
                    b.getImpuesto().getCodigo(),
                    b.getAnio(),
                    b.getNumeroPeriodo(),
                    b.getFechaVencimiento(),
                    d.diasMora(),
                    d.principal(),
                    d.intereses(),
                    d.multa(),
                    d.total()
                );
            })
            .toList();
    }
}
