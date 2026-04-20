package com.erp.fabrika.service;

import com.erp.fabrika.dto.StockMovementResponseDto;
import com.erp.fabrika.exception.ReportGenerationException;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String[] HEADER = {
            "Tarih",
            "Urun",
            "Islem Tipi",
            "Miktar",
            "Kaynak Depo",
            "Hedef Depo",
            "Personel"
    };

    public ByteArrayInputStream exportMovementsToExcel(List<StockMovementResponseDto> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Stok Hareketleri");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADER.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADER[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (StockMovementResponseDto item : rows) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(formatDate(item.getMovementAt()));
                row.createCell(1).setCellValue(safe(item.getProductName()));
                row.createCell(2).setCellValue(safe(item.getMovementType()));
                row.createCell(3).setCellValue(item.getQuantity() == null ? 0 : item.getQuantity());
                row.createCell(4).setCellValue(safe(item.getSourceWarehouseName()));
                row.createCell(5).setCellValue(safe(item.getTargetWarehouseName()));
                row.createCell(6).setCellValue(resolvePerson(item));
            }

            for (int i = 0; i < HEADER.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new ReportGenerationException("Excel raporu olusturulamadi.", e);
        }
    }

    public ByteArrayInputStream exportMovementsToPdf(List<StockMovementResponseDto> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Stok Hareketleri Raporu", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(HEADER.length);
            table.setWidthPercentage(100);

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            for (String col : HEADER) {
                PdfPCell c = new PdfPCell(new Phrase(col, headerFont));
                c.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
                table.addCell(c);
            }

            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            for (StockMovementResponseDto item : rows) {
                table.addCell(new Phrase(formatDate(item.getMovementAt()), bodyFont));
                table.addCell(new Phrase(safe(item.getProductName()), bodyFont));
                table.addCell(new Phrase(safe(item.getMovementType()), bodyFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity() == null ? 0 : item.getQuantity()), bodyFont));
                table.addCell(new Phrase(safe(item.getSourceWarehouseName()), bodyFont));
                table.addCell(new Phrase(safe(item.getTargetWarehouseName()), bodyFont));
                table.addCell(new Phrase(resolvePerson(item), bodyFont));
            }

            document.add(table);
            document.close();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new ReportGenerationException("PDF raporu olusturulamadi.", e);
        }
    }

    private static String resolvePerson(StockMovementResponseDto item) {
        if (item.getCreatedByPersonnelName() != null && !item.getCreatedByPersonnelName().isBlank()) {
            return item.getCreatedByPersonnelName();
        }
        return safe(item.getCreatedByUsername());
    }

    private static String formatDate(Instant instant) {
        if (instant == null) {
            return "";
        }
        return DATE_TIME_FORMATTER.format(instant.atZone(ZoneId.systemDefault()));
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
