package com.corebanking.fileexport.exporter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.ZoneOffset;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.AxisPosition;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.XDDFChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFChartLegend;
import org.apache.poi.xddf.usermodel.chart.XDDFCategoryAxis;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFValueAxis;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.springframework.stereotype.Component;

import com.corebanking.fileexport.StatementExportData;
import com.corebanking.fileexport.StatementTransactionRow;

@Component
public class ExcelStatementExporter implements StatementExporter {
    private static final String FONT_NAME = "Arial";

    @Override
    public byte[] export(StatementExportData data) {
        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Sao ke");
            CellStyle titleStyle = _titleStyle(workbook);
            CellStyle headerStyle = _headerStyle(workbook);
            CellStyle moneyStyle = _moneyStyle(workbook);
            CellStyle dateStyle = _dateStyle(workbook);

            _writeHeader(sheet, data, titleStyle);
            int headerRowIndex = 4;
            _writeColumnHeaders(sheet, headerRowIndex, headerStyle);
            int firstDataRow = headerRowIndex + 1;
            _writeRows(sheet, data, firstDataRow, moneyStyle, dateStyle);
            int totalRowIndex = firstDataRow + data.rows().size();
            _writeTotal(sheet, data, totalRowIndex, headerStyle, moneyStyle);
            _writeChart((XSSFSheet) sheet, data, firstDataRow, totalRowIndex);

            for (int column = 0; column < 8; column++) {
                sheet.autoSizeColumn(column);
            }
            sheet.setColumnHidden(8, true);
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate Excel statement", exception);
        }
    }

    @Override
    public String contentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String extension() {
        return "xlsx";
    }

    private void _writeHeader(Sheet sheet, StatementExportData data, CellStyle titleStyle) {
        Row bankRow = sheet.createRow(0);
        bankRow.createCell(0).setCellValue("Ngân hàng XYZ");
        bankRow.getCell(0).setCellStyle(titleStyle);
        Row titleRow = sheet.createRow(1);
        titleRow.createCell(0).setCellValue("SAO KÊ TÀI KHOẢN");
        titleRow.getCell(0).setCellStyle(titleStyle);
        Row accountRow = sheet.createRow(2);
        accountRow.createCell(0).setCellValue(
                "Tài khoản: " + data.account().getId() + " - " + data.customerName());
        Row periodRow = sheet.createRow(3);
        periodRow.createCell(0).setCellValue(
                "Thời gian: " + data.fromDate() + " đến " + data.toDate());
    }

    private void _writeColumnHeaders(Sheet sheet, int rowIndex, CellStyle style) {
        String[] headers = {
                "Ngày/giờ", "Số tiền ghi nợ (Debit)", "Số tiền ghi có (Credit)",
                "Phí giao dịch (Fee)", "Số dư", "Loại giao dịch", "Người gửi", "Người nhận"
        };
        Row row = sheet.createRow(rowIndex);
        for (int index = 0; index < headers.length; index++) {
            Cell cell = row.createCell(index);
            cell.setCellValue(headers[index]);
            cell.setCellStyle(style);
        }
    }

    private void _writeRows(
            Sheet sheet,
            StatementExportData data,
            int firstRowIndex,
            CellStyle moneyStyle,
            CellStyle dateStyle) {
        for (int index = 0; index < data.rows().size(); index++) {
            StatementTransactionRow statementRow = data.rows().get(index);
            Row row = sheet.createRow(firstRowIndex + index);
            row.createCell(0).setCellValue(statementRow.transactionTime()
                    .atZone(ZoneOffset.UTC).toLocalDateTime());
            row.getCell(0).setCellStyle(dateStyle);
            _setMoney(row.createCell(1), statementRow.debit(), moneyStyle);
            _setMoney(row.createCell(2), statementRow.credit(), moneyStyle);
            _setMoney(row.createCell(3), statementRow.fee(), moneyStyle);
            _setMoney(row.createCell(4), statementRow.balance(), moneyStyle);
            row.createCell(5).setCellValue(statementRow.transactionType().name());
            row.createCell(6).setCellValue(_valueOrEmpty(statementRow.senderName()));
            row.createCell(7).setCellValue(_valueOrEmpty(statementRow.receiverName()));
            row.createCell(8).setCellValue(statementRow.transactionTime()
                    .atZone(ZoneOffset.UTC).toLocalDateTime().toString());
        }
    }

    private void _writeTotal(
            Sheet sheet,
            StatementExportData data,
            int rowIndex,
            CellStyle headerStyle,
            CellStyle moneyStyle) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue("TỔNG");
        row.getCell(0).setCellStyle(headerStyle);
        _setMoney(row.createCell(1), data.totalDebit(), moneyStyle);
        _setMoney(row.createCell(2), data.totalCredit(), moneyStyle);
        _setMoney(row.createCell(3), data.totalFee(), moneyStyle);
        _setMoney(row.createCell(4), data.endingBalance(), moneyStyle);
        for (int index = 1; index <= 4; index++) {
            row.getCell(index).setCellStyle(headerStyle);
        }
    }

    private void _writeChart(XSSFSheet sheet, StatementExportData data, int firstRow, int totalRow) {
        if (data.rows().isEmpty()) {
            return;
        }
        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        ClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 9, 4, 17, 20);
        var chart = drawing.createChart(anchor);
        chart.setTitleText("Xu hướng giao dịch");
        chart.setTitleOverlay(false);
        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(org.apache.poi.xddf.usermodel.chart.LegendPosition.BOTTOM);
        XDDFCategoryAxis categoryAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis valueAxis = chart.createValueAxis(AxisPosition.LEFT);
        XDDFChartData chartData = chart.createData(ChartTypes.LINE, categoryAxis, valueAxis);
        XDDFDataSource<String> categories = XDDFDataSourcesFactory.fromStringCellRange(
                sheet, new CellRangeAddress(firstRow, totalRow - 1, 8, 8));
        XDDFNumericalDataSource<Double> debit = XDDFDataSourcesFactory.fromNumericCellRange(
                sheet, new CellRangeAddress(firstRow, totalRow - 1, 1, 1));
        XDDFNumericalDataSource<Double> credit = XDDFDataSourcesFactory.fromNumericCellRange(
                sheet, new CellRangeAddress(firstRow, totalRow - 1, 2, 2));
        XDDFChartData.Series debitSeries = chartData.addSeries(categories, debit);
        debitSeries.setTitle("Debit", null);
        XDDFChartData.Series creditSeries = chartData.addSeries(categories, credit);
        creditSeries.setTitle("Credit", null);
        chart.plot(chartData);
    }

    private CellStyle _titleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName(FONT_NAME);
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        return style;
    }

    private CellStyle _headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName(FONT_NAME);
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    private CellStyle _moneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.##"));
        return style;
    }

    private CellStyle _dateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("dd/MM/yyyy HH:mm:ss"));
        return style;
    }

    private void _setMoney(Cell cell, BigDecimal value, CellStyle style) {
        cell.setCellValue(value == null ? 0 : value.doubleValue());
        cell.setCellStyle(style);
    }

    private String _valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
