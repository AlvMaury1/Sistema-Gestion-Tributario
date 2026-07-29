package com.tributario.grupo10.modules.reporte.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.tributario.grupo10.modules.reporte.dto.MorosidadFilaResponse;
import com.tributario.grupo10.modules.reporte.dto.RecaudacionFilaResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class ReporteExportService {

    public byte[] recaudacionPdf(List<RecaudacionFilaResponse> filas) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(30, 58, 95));
            Font sub = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Font header = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font body = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            Paragraph t = new Paragraph("Reporte de Recaudacion Tributaria", titulo);
            t.setAlignment(Element.ALIGN_CENTER);
            doc.add(t);

            Paragraph fecha = new Paragraph(
                "Generado el " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                sub);
            fecha.setAlignment(Element.ALIGN_CENTER);
            fecha.setSpacingAfter(15);
            doc.add(fecha);

            PdfPTable tabla = new PdfPTable(6);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1, 1, 2, 2.5f, 2.5f, 2});

            String[] cabeceras = {"Anio", "Periodo", "Impuesto", "Recaudado (Bs)", "Periodo anterior", "Variacion (%)"};
            for (String h : cabeceras) {
                PdfPCell c = new PdfPCell(new Paragraph(h, header));
                c.setBackgroundColor(new Color(30, 58, 95));
                c.setPadding(6);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                tabla.addCell(c);
            }
            for (RecaudacionFilaResponse f : filas) {
                tabla.addCell(cellBody(String.valueOf(f.anio()), body));
                tabla.addCell(cellBody(String.valueOf(f.numeroPeriodo()), body));
                tabla.addCell(cellBody(f.impuestoCodigo(), body));
                tabla.addCell(cellBody(f.recaudado().toPlainString(), body));
                tabla.addCell(cellBody(f.periodoAnterior().toPlainString(), body));
                tabla.addCell(cellBody(f.variacionPorcentual().toPlainString() + " %", body));
            }
            doc.add(tabla);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Error generando PDF de recaudacion", e);
            throw new IllegalStateException("No se pudo generar el PDF: " + e.getMessage(), e);
        }
    }

    public byte[] morosidadXlsx(List<MorosidadFilaResponse> filas) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet hoja = wb.createSheet("Morosidad");
            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] cabeceras = {
                "Boleta", "NIT", "Contribuyente", "Impuesto", "Anio", "Periodo",
                "Vencimiento", "Dias mora", "Principal actualizado", "Intereses", "Multa", "Total actualizado"
            };
            Row header = hoja.createRow(0);
            for (int i = 0; i < cabeceras.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cabeceras[i]);
                c.setCellStyle(headerStyle);
            }
            int filaIdx = 1;
            for (MorosidadFilaResponse f : filas) {
                Row r = hoja.createRow(filaIdx++);
                r.createCell(0).setCellValue(f.numeroBoleta());
                r.createCell(1).setCellValue(f.contribuyenteNit());
                r.createCell(2).setCellValue(f.contribuyenteDenominacion());
                r.createCell(3).setCellValue(f.impuestoCodigo());
                r.createCell(4).setCellValue(f.anio());
                r.createCell(5).setCellValue(f.numeroPeriodo());
                r.createCell(6).setCellValue(f.fechaVencimiento() == null ? "" : f.fechaVencimiento().toString());
                r.createCell(7).setCellValue(f.diasMora());
                r.createCell(8).setCellValue(f.principalActualizado().doubleValue());
                r.createCell(9).setCellValue(f.intereses().doubleValue());
                r.createCell(10).setCellValue(f.multa().doubleValue());
                r.createCell(11).setCellValue(f.totalActualizado().doubleValue());
            }
            for (int i = 0; i < cabeceras.length; i++) {
                hoja.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Error generando XLSX de morosidad", e);
            throw new IllegalStateException("No se pudo generar el XLSX: " + e.getMessage(), e);
        }
    }

    private PdfPCell cellBody(String texto, Font font) {
        PdfPCell c = new PdfPCell(new Paragraph(texto, font));
        c.setPadding(5);
        return c;
    }
}
