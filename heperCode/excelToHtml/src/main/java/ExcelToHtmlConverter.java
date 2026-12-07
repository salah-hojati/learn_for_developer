import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExcelToHtmlConverter {
    
    private static final String CSS_TEMPLATE = """
        <style>
            body {
                font-family: 'Segoe UI', 'Arial', 'Verdana', sans-serif;
                margin: 20px;
                background-color: #f5f5f5;
            }
            
            .sheet-container {
                margin-bottom: 40px;
                background: white;
                border-radius: 8px;
                box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                padding: 20px;
            }
            
            .sheet-title {
                font-size: 20px;
                font-weight: bold;
                margin-bottom: 15px;
                color: #2c3e50;
                border-bottom: 2px solid #3498db;
                padding-bottom: 10px;
            }
            
            .excel-table {
                border-collapse: collapse;
                width: 100%;
                min-width: 800px;
                overflow-x: auto;
                display: block;
            }
            
            .excel-table th, .excel-table td {
                border: 1px solid #bdc3c7;
                padding: 8px 12px;
                text-align: left;
                vertical-align: top;
                font-size: 13px;
                line-height: 1.5;
                word-wrap: break-word;
                max-width: 300px;
            }
            
            .excel-table th {
                background-color: #34495e;
                color: white;
                font-weight: 600;
            }
            
            .excel-table tr:nth-child(even) {
                background-color: #f8f9fa;
            }
            
            .excel-table tr:hover {
                background-color: #e8f4f8;
            }
            
            .excel-table td[data-rtl="true"] {
                direction: rtl;
                text-align: right;
                font-family: 'Tahoma', 'Arial', sans-serif;
            }
            
            .excel-table td[data-ltr="true"] {
                direction: ltr;
                text-align: left;
            }
            
            .merged-cell {
                background-color: #eaf2f8 !important;
                font-weight: 500;
            }
            
            .row-header {
                background-color: #f1c40f !important;
                font-weight: bold;
            }
            
            .cell-number {
                text-align: center !important;
                font-family: 'Courier New', monospace;
            }
            
            .cell-string {
                font-family: 'Tahoma', 'Arial', sans-serif;
            }
            
            .empty-cell {
                color: #95a5a6;
                font-style: italic;
            }
            
            .status-pass {
                color: #27ae60;
                font-weight: bold;
            }
            
            .status-fail {
                color: #e74c3c;
                font-weight: bold;
            }
            
            .status-unknown {
                color: #f39c12;
                font-weight: bold;
            }
            
            .sheet-info {
                color: #7f8c8d;
                font-size: 12px;
                margin-top: 5px;
                font-style: italic;
            }
            
            @media print {
                body { background: white; }
                .sheet-container { box-shadow: none; border: 1px solid #ddd; }
                .excel-table { display: table; }
            }
        </style>
    """;

    private static final String SCRIPT_TEMPLATE = """
        <script>
            function detectRTL(text) {
                if (!text) return false;
                // Check for Persian/Arabic/Urdu characters
                return /[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF\\uFB50-\\uFDFF\\uFE70-\\uFEFF]/.test(text);
            }
            
            function autoDetectDirection() {
                document.querySelectorAll('.excel-table td, .excel-table th').forEach(cell => {
                    const text = cell.textContent.trim();
                    if (text && detectRTL(text)) {
                        cell.setAttribute('data-rtl', 'true');
                        cell.style.direction = 'rtl';
                        cell.style.textAlign = 'right';
                    }
                });
            }
            
            // Run on load
            document.addEventListener('DOMContentLoaded', autoDetectDirection);
        </script>
    """;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java ExcelToHtmlConverter <excel-file-path> [output-html-path]");
            System.out.println("Example: java ExcelToHtmlConverter data.xlsx output.html");
            System.exit(1);
        }

        String excelPath = args[0];
        String outputPath = args.length > 1 ? args[1] : getDefaultOutputPath(excelPath);

        try {
            convertExcelToHtml(excelPath, outputPath);
            System.out.println("Conversion completed successfully!");
            System.out.println("Output saved to: " + outputPath);
        } catch (Exception e) {
            System.err.println("Error converting Excel to HTML: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static String getDefaultOutputPath(String excelPath) {
        String baseName = new File(excelPath).getName();
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = baseName.substring(0, dotIndex);
        }
        return baseName + "_" + 
               LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
               ".html";
    }

    public static void convertExcelToHtml(String excelPath, String outputPath) throws IOException {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"fa\" dir=\"auto\">\n");
        html.append("<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("<title>").append(escapeHtml(new File(excelPath).getName())).append("</title>\n");
        html.append(CSS_TEMPLATE);
        html.append("</head>\n");
        html.append("<body>\n");

        html.append("<h1 style=\"text-align:center;color:#2c3e50;\">");
        html.append("📊 ").append(escapeHtml(new File(excelPath).getName()));
        html.append("</h1>\n");
        html.append("<p style=\"text-align:center;color:#7f8c8d;\">");
        html.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        html.append("</p>\n");

        // Process each sheet
        try (Workbook workbook = WorkbookFactory.create(new FileInputStream(excelPath))) {
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                html.append(processSheet(sheet, sheetIndex));
            }
        }

        html.append(SCRIPT_TEMPLATE);
        html.append("</body>\n");
        html.append("</html>\n");

        // Write output
        Files.write(Paths.get(outputPath), html.toString().getBytes("UTF-8"));
    }

    private static String processSheet(Sheet sheet, int index) {
        StringBuilder html = new StringBuilder();
        
        html.append("<div class=\"sheet-container\">\n");
        html.append("<div class=\"sheet-title\">");
        html.append("📋 ").append(escapeHtml(sheet.getSheetName()));
        html.append(" <span class=\"sheet-info\">(Sheet ").append(index + 1).append(")</span>");
        html.append("</div>\n");

        html.append("<div style=\"overflow-x: auto;\">\n");
        html.append("<table class=\"excel-table\">\n");

        // Determine the actual number of columns considering merged cells
        int maxColumns = getMaxColumns(sheet);
        int firstRowNum = sheet.getFirstRowNum();
        int lastRowNum = sheet.getLastRowNum();

        // Track merged cells for proper rendering
        java.util.Map<String, CellRangeAddress> mergedCells = new java.util.HashMap<>();
        for (CellRangeAddress range : sheet.getMergedRegions()) {
            for (int row = range.getFirstRow(); row <= range.getLastRow(); row++) {
                for (int col = range.getFirstColumn(); col <= range.getLastColumn(); col++) {
                    mergedCells.put(row + "," + col, range);
                }
            }
        }

        // Process rows
        for (int rowNum = firstRowNum; rowNum <= lastRowNum; rowNum++) {
            Row row = sheet.getRow(rowNum);
            if (row == null) {
                html.append("<tr class=\"empty-row\">");
                for (int col = 0; col < maxColumns; col++) {
                    html.append("<td class=\"empty-cell\">�</td>");
                }
                html.append("</tr>\n");
                continue;
            }

            html.append("<tr>");
            
            for (int col = 0; col < maxColumns; col++) {
                String cellKey = rowNum + "," + col;
                CellRangeAddress mergedRange = mergedCells.get(cellKey);
                
                // Skip if this cell is part of a merged region but not the top-left
                if (mergedRange != null && 
                    (mergedRange.getFirstRow() != rowNum || mergedRange.getFirstColumn() != col)) {
                    continue;
                }

                Cell cell = row.getCell(col);
                boolean isMerged = mergedRange != null;
                
                // Get cell style attributes
                String value = getCellValue(cell);
                String styleClass = getCellStyleClass(cell);
                String extraAttributes = isMerged ? 
                    getMergedAttributes(mergedRange, rowNum, col) : "";

                // Determine if this is a header row (based on cell content or position)
                boolean isHeader = isHeaderRow(row, col, value);

                html.append("<td");
                html.append(" class=\"").append(styleClass);
                if (isMerged) html.append(" merged-cell");
                if (isHeader) html.append(" row-header");
                html.append("\"");
                html.append(extraAttributes);
                html.append(">");
                
                html.append(formatCellContent(value));
                html.append("</td>\n");
            }
            
            html.append("</tr>\n");
        }

        html.append("</table>\n");
        html.append("</div>\n");
        html.append("</div>\n");

        return html.toString();
    }

    private static int getMaxColumns(Sheet sheet) {
        int maxCols = 0;
        for (Row row : sheet) {
            int rowCols = 0;
            for (Cell cell : row) {
                rowCols = Math.max(rowCols, cell.getColumnIndex() + 1);
            }
            maxCols = Math.max(maxCols, rowCols);
        }
        // Also consider merged cells
        for (CellRangeAddress range : sheet.getMergedRegions()) {
            maxCols = Math.max(maxCols, range.getLastColumn() + 1);
        }
        return Math.max(maxCols, 1);
    }

    private static String getMergedAttributes(CellRangeAddress range, int currentRow, int currentCol) {
        int rowspan = range.getLastRow() - range.getFirstRow() + 1;
        int colspan = range.getLastColumn() - range.getFirstColumn() + 1;
        
        StringBuilder attrs = new StringBuilder();
        if (rowspan > 1) attrs.append(" rowspan=\"").append(rowspan).append("\"");
        if (colspan > 1) attrs.append(" colspan=\"").append(colspan).append("\"");
        return attrs.toString();
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                double numValue = cell.getNumericCellValue();
                if (numValue == (long) numValue) {
                    return String.valueOf((long) numValue);
                }
                return String.valueOf(numValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return getCellValue(cell.getCachedFormulaResultType());
                } catch (Exception e) {
                    return cell.getCellFormula();
                }
            case BLANK:
            default:
                return "";
        }
    }

    private static String getCellValue(CellType type) {
        return "";
    }

    private static String getCellStyleClass(Cell cell) {
        if (cell == null) return "empty-cell";
        
        StringBuilder classes = new StringBuilder("cell-");
        
        switch (cell.getCellType()) {
            case NUMERIC:
                classes.append("number");
                break;
            case STRING:
                classes.append("string");
                break;
            case BOOLEAN:
                classes.append("boolean");
                break;
            default:
                classes.append("default");
                break;
        }
        
        // Add status classes for common status values
        if (cell.getCellType() == CellType.STRING) {
            String value = cell.getStringCellValue();
            if ("pass".equalsIgnoreCase(value) || "passed".equalsIgnoreCase(value)) {
                classes.append(" status-pass");
            } else if ("fail".equalsIgnoreCase(value) || "failed".equalsIgnoreCase(value)) {
                classes.append(" status-fail");
            }
        }
        
        return classes.toString();
    }

    private static boolean isHeaderRow(Row row, int col, String value) {
        if (row == null) return false;
        
        // Check if first row
        if (row.getRowNum() == 0) return true;
        
        // Check if value indicates a header (common patterns)
        if (value != null && !value.isEmpty()) {
            String lower = value.toLowerCase();
            // Common header patterns
            if (lower.matches(".*(id|شناسه|name|نام|title|عنوان|date|تاریخ|number|شماره).*")) {
                return true;
            }
        }
        
        // Check for bold or other formatting
        // This is a simple heuristic - you may want to expand this
        return false;
    }

    private static String formatCellContent(String value) {
        if (value == null || value.isEmpty()) {
            return "<span class=\"empty-cell\">�</span>";
        }
        
        // Escape HTML
        String escaped = escapeHtml(value);
        
        // Handle newlines
        escaped = escaped.replace("\n", "<br>");
        
        // Wrap in appropriate container
        return escaped;
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '&': sb.append("&amp;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}