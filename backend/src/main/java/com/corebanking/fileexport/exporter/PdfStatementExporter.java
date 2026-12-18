package com.corebanking.fileexport.exporter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.ZoneOffset;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.corebanking.fileexport.StatementExportData;
import com.corebanking.fileexport.StatementTransactionRow;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class PdfStatementExporter implements StatementExporter {
    private final String configuredFontPath;

    public PdfStatementExporter(
            @Value("${file-export.pdf-font-path:${FILE_EXPORT_PDF_FONT_PATH:/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf}}")
            String configuredFontPath) {
        this.configuredFontPath = configuredFontPath;
    }

    @Override
    public byte[] export(StatementExportData data) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(document, output);
            BaseFont baseFont = BaseFont.createFont(
                    _fontPath(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font titleFont = new Font(baseFont, 14, Font.BOLD);
            Font normalFont = new Font(baseFont, 8, Font.NORMAL);
            Font headerFont = new Font(baseFont, 8, Font.BOLD);
            document.open();
            document.add(new Paragraph("Ngân hàng XYZ", titleFont));
            document.add(new Paragraph("SAO KÊ TÀI KHOẢN", titleFont));
            document.add(new Paragraph(
                    "Tài khoản: " + data.account().getId() + " - " + data.customerName(), normalFont));
            document.add(new Paragraph(
                    "Thời gian: " + data.fromDate() + " đến " + data.toDate(), normalFont));
            document.add(new Paragraph(" "));
            _writeTable(document, data, normalFont, headerFont);
            document.close();
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Could not generate PDF statement", exception);
        }
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }

    @Override
    public String extension() {
        return "pdf";
    }

    private void _writeTable(
            Document document,
            StatementExportData data,
            Font normalFont,
            Font headerFont) throws DocumentException {
        String[] headers = {
                "Ngày/giờ", "Debit", "Credit", "Phí", "Số dư", "Loại", "Người gửi", "Người nhận"
        };
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setPadding(5);
            table.addCell(cell);
        }
        for (StatementTransactionRow row : data.rows()) {
            table.addCell(_phrase(row.transactionTime().atZone(ZoneOffset.UTC)
                    .toLocalDateTime().toString(), normalFont));
            table.addCell(_phrase(_formatMoney(row.debit()), normalFont));
            table.addCell(_phrase(_formatMoney(row.credit()), normalFont));
            table.addCell(_phrase(_formatMoney(row.fee()), normalFont));
            table.addCell(_phrase(_formatMoney(row.balance()), normalFont));
            table.addCell(_phrase(row.transactionType().name(), normalFont));
            table.addCell(_phrase(_valueOrEmpty(row.senderName()), normalFont));
            table.addCell(_phrase(_valueOrEmpty(row.receiverName()), normalFont));
        }
        table.addCell(new Phrase("TỔNG", headerFont));
        table.addCell(_phrase(_formatMoney(data.totalDebit()), headerFont));
        table.addCell(_phrase(_formatMoney(data.totalCredit()), headerFont));
        table.addCell(_phrase(_formatMoney(data.totalFee()), headerFont));
        table.addCell(_phrase(_formatMoney(data.endingBalance()), headerFont));
        table.addCell(new Phrase("", headerFont));
        table.addCell(new Phrase("", headerFont));
        table.addCell(new Phrase("", headerFont));
        document.add(table);
    }

    private PdfPCell _phrase(String value, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(value, font));
        cell.setPadding(4);
        return cell;
    }

    private String _valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String _formatMoney(BigDecimal value) {
        DecimalFormat format = new DecimalFormat(
                "#,##0.##",
                DecimalFormatSymbols.getInstance(Locale.US));
        return format.format(value == null ? BigDecimal.ZERO : value);
    }

    private String _fontPath() {
        if (configuredFontPath != null && Files.exists(Path.of(configuredFontPath))) {
            return configuredFontPath;
        }
        String windowsFont = "C:/Windows/Fonts/arial.ttf";
        if (Files.exists(Path.of(windowsFont))) {
            return windowsFont;
        }
        return "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf";
    }
}
