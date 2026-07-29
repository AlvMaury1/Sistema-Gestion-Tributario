package com.tributario.grupo10.modules.reporte.service;

import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.Pago;
import com.tributario.grupo10.modules.pago.repository.PagoRepository;
import com.tributario.grupo10.modules.reporte.dto.RecaudacionFilaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReporteRecaudacionService {

    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public List<RecaudacionFilaResponse> generar(Integer fromYear, Integer fromPeriod,
                                                 Integer toYear, Integer toPeriod,
                                                 String taxCode) {
        LocalDate desde = LocalDate.of(fromYear, fromPeriod, 1);
        LocalDate hasta = LocalDate.of(toYear, toPeriod, 1).plusMonths(1).minusDays(1);
        LocalDateTime desdeDt = desde.atStartOfDay();
        LocalDateTime hastaDt = hasta.atTime(23, 59, 59);

        List<Pago> pagos = pagoRepository.findByFechaPagoBetween(desdeDt, hastaDt).stream()
            .filter(p -> p.getBoleta() != null
                && p.getBoleta().getEstado() == EstadoBoleta.PAGADA
                && (taxCode == null || taxCode.equalsIgnoreCase(p.getBoleta().getImpuesto().getCodigo())))
            .toList();

        Map<String, BigDecimal> acumuladoPorClave = new HashMap<>();
        for (Pago p : pagos) {
            String clave = p.getBoleta().getAnio() + "-" + p.getBoleta().getNumeroPeriodo() + "-"
                + p.getBoleta().getImpuesto().getCodigo();
            acumuladoPorClave.merge(clave, p.getImporte(), BigDecimal::add);
        }

        List<RecaudacionFilaResponse> filas = new ArrayList<>();
        acumuladoPorClave.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> {
                String[] partes = e.getKey().split("-");
                Short anio = Short.valueOf(partes[0]);
                Short periodo = Short.valueOf(partes[1]);
                String impuesto = partes[2];
                BigDecimal recaudado = e.getValue().setScale(2, RoundingMode.HALF_UP);
                Short periodoAnt = (short) (periodo == 1 ? 12 : periodo - 1);
                Short anioAnt = (short) (periodo == 1 ? anio - 1 : anio);
                String claveAnt = anioAnt + "-" + periodoAnt + "-" + impuesto;
                BigDecimal anterior = acumuladoPorClave.getOrDefault(claveAnt, BigDecimal.ZERO);
                BigDecimal variacion = BigDecimal.ZERO;
                if (anterior.signum() > 0) {
                    variacion = recaudado.subtract(anterior).multiply(new BigDecimal("100"))
                        .divide(anterior, 2, RoundingMode.HALF_UP);
                }
                filas.add(new RecaudacionFilaResponse(anio, periodo, impuesto, recaudado, anterior, variacion));
            });
        return filas;
    }
}
