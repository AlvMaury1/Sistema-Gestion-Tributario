package com.tributario.grupo10.modules.reporte.controller;

import com.tributario.grupo10.modules.reporte.dto.MorosidadFilaResponse;
import com.tributario.grupo10.modules.reporte.dto.RecaudacionFilaResponse;
import com.tributario.grupo10.modules.reporte.service.ReporteExportService;
import com.tributario.grupo10.modules.reporte.service.ReporteMorosidadService;
import com.tributario.grupo10.modules.reporte.service.ReporteRecaudacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReporteController {

    private final ReporteRecaudacionService recaudacionService;
    private final ReporteMorosidadService morosidadService;
    private final ReporteExportService exportService;

    @GetMapping("/recaudacion")
    public ResponseEntity<List<RecaudacionFilaResponse>> recaudacion(
        @RequestParam Integer fromYear,
        @RequestParam Integer fromPeriod,
        @RequestParam Integer toYear,
        @RequestParam Integer toPeriod,
        @RequestParam(required = false) String taxCode
    ) {
        return ResponseEntity.ok(recaudacionService.generar(fromYear, fromPeriod, toYear, toPeriod, taxCode));
    }

    @GetMapping("/morosidad")
    public ResponseEntity<List<MorosidadFilaResponse>> morosidad(
        @RequestParam(required = false) LocalDate calculationDate,
        @RequestParam(required = false) String taxCode,
        @RequestParam(required = false) String categoria
    ) {
        return ResponseEntity.ok(morosidadService.generar(calculationDate, taxCode, categoria));
    }

    @GetMapping("/recaudacion/export")
    public ResponseEntity<byte[]> recaudacionPdf(
        @RequestParam Integer fromYear,
        @RequestParam Integer fromPeriod,
        @RequestParam Integer toYear,
        @RequestParam Integer toPeriod,
        @RequestParam(required = false) String taxCode
    ) {
        List<RecaudacionFilaResponse> filas = recaudacionService.generar(fromYear, fromPeriod, toYear, toPeriod, taxCode);
        byte[] pdf = exportService.recaudacionPdf(filas);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"recaudacion.pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    @GetMapping("/morosidad/export")
    public ResponseEntity<byte[]> morosidadExcel(
        @RequestParam(required = false) LocalDate calculationDate,
        @RequestParam(required = false) String taxCode,
        @RequestParam(required = false) String categoria
    ) {
        List<MorosidadFilaResponse> filas = morosidadService.generar(calculationDate, taxCode, categoria);
        byte[] xlsx = exportService.morosidadXlsx(filas);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"morosidad.xlsx\"")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(xlsx);
    }
}
