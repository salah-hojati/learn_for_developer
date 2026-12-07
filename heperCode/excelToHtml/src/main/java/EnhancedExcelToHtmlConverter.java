import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

public class EnhancedExcelToHtmlConverter {

    // Unicode ranges for Persian/Arabic scripts
    private static final String PERSIAN_UNICODE_RANGE = "[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF\\uFB50-\\uFDFF\\uFE70-\\uFEFF]";
    private static final Pattern PERSIAN_PATTERN = Pattern.compile(PERSIAN_UNICODE_RANGE);

    // Common Persian headers
    private static final Set<String> PERSIAN_HEADERS = new HashSet<>(Arrays.asList(
            "شناسه", "کامپوننت", "سناریو", "اولویت", "عنوان تست کیس",
            "پیش نیاز", "گامها", "ورودی", "خروجی", "داده های تست",
            "نتیجه مورد انتظار", "نتیجه مشاهده شده", "وضعیت"
    ));

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java EnhancedExcelToHtmlConverter <excel-file-path> [output-html-path]");
            System.exit(1);
        }

        String excelPath = args[0];
        String outputPath = args.length > 1 ? args[1] : getDefaultOutputPath(excelPath);

        try {
            convertExcelToHtml(excelPath, outputPath);
            System.out.println("✅ Conversion completed successfully!");
            System.out.println("📄 Output saved to: " + outputPath);
        } catch (Exception e) {
            System.err.println("❌ Error converting Excel to HTML: " + e.getMessage());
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
        html.append(getEnhancedCss());
        html.append("</head>\n");
        html.append("<body>\n");

        // Add header
        html.append("<div class=\"main-header\">\n");
        html.append("<h1>📊 ").append(escapeHtml(new File(excelPath).getName())).append("</h1>\n");
        html.append("<p class=\"timestamp\">⏰ Generated: ").append(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        ).append("</p>\n");
        html.append("</div>\n");

        // Process sheets
        try (Workbook workbook = WorkbookFactory.create(new FileInputStream(excelPath))) {
            int sheetCount = workbook.getNumberOfSheets();

            // Navigation for multi-sheet
            if (sheetCount > 1) {
                html.append("<div class=\"sheet-nav\">\n");
                html.append("<p>📑 Sheets: ");
                for (int i = 0; i < sheetCount; i++) {
                    String sheetName = workbook.getSheetAt(i).getSheetName();
                    html.append("<a href=\"#sheet-").append(i).append("\">")
                            .append(escapeHtml(sheetName))
                            .append("</a>");
                    if (i < sheetCount - 1) html.append(" | ");
                }
                html.append("</p>\n");
                html.append("</div>\n");
            }

            for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                html.append(processSheetEnhanced(sheet, sheetIndex));
            }
        }

        html.append(getEnhancedScript());
        html.append("</body>\n");
        html.append("</html>\n");

        Files.write(Paths.get(outputPath), html.toString().getBytes("UTF-8"));
    }

    private static String processSheetEnhanced(Sheet sheet, int index) {
        StringBuilder html = new StringBuilder();

        html.append("<div class=\"sheet-container\" id=\"sheet-").append(index).append("\">\n");
        html.append("<div class=\"sheet-header\">\n");
        html.append("<h2>📋 ").append(escapeHtml(sheet.getSheetName())).append("</h2>\n");
        html.append("<span class=\"sheet-info\">Sheet ").append(index + 1).append(" • ")
                .append(sheet.getPhysicalNumberOfRows()).append(" rows")
                .append("</span>\n");
        html.append("</div>\n");

        html.append("<div class=\"table-wrapper\">\n");
        html.append("<table class=\"excel-table enhanced\">\n");

        // Get all merged regions
        List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();
        Set<String> mergedCellSet = new HashSet<>();
        Map<String, CellRangeAddress> mergedRangeMap = new HashMap<>();

        for (CellRangeAddress range : mergedRegions) {
            for (int r = range.getFirstRow(); r <= range.getLastRow(); r++) {
                for (int c = range.getFirstColumn(); c <= range.getLastColumn(); c++) {
                    String key = r + "," + c;
                    mergedCellSet.add(key);
                    if (r == range.getFirstRow() && c == range.getFirstColumn()) {
                        mergedRangeMap.put(key, range);
                    }
                }
            }
        }

        // Determine max columns
        int maxCols = getMaxColumns(sheet);

        // Track if we've rendered column headers
        boolean headerRendered = false;
        int firstRowNum = sheet.getFirstRowNum();
        int lastRowNum = sheet.getLastRowNum();

        // Process each row
        for (int rowNum = firstRowNum; rowNum <= lastRowNum; rowNum++) {
            Row row = sheet.getRow(rowNum);

            html.append("<tr>");

            for (int colNum = 0; colNum < maxCols; colNum++) {
                String cellKey = rowNum + "," + colNum;

                // Skip merged cells that are not the top-left
                if (mergedCellSet.contains(cellKey)) {
                    CellRangeAddress range = mergedRangeMap.get(cellKey);
                    if (range != null && (range.getFirstRow() != rowNum || range.getFirstColumn() != colNum)) {
                        continue;
                    }
                }

                Cell cell = row != null ? row.getCell(colNum) : null;
                String value = getEnhancedCellValue(cell);

                // Determine cell attributes
                boolean isHeader = isHeaderCell(rowNum, colNum, value);
                boolean isPersian = containsPersian(value);
                boolean isMerged = mergedCellSet.contains(cellKey);
                CellRangeAddress mergedRange = mergedRangeMap.get(cellKey);

                // Build cell attributes
                Map<String, String> attrs = new LinkedHashMap<>();
                attrs.put("class", buildCellClass(isHeader, isPersian, isMerged, value));
                attrs.put("data-rtl", String.valueOf(isPersian));
                attrs.put("data-row", String.valueOf(rowNum));
                attrs.put("data-col", String.valueOf(colNum));

                if (isMerged && mergedRange != null) {
                    int rowspan = mergedRange.getLastRow() - mergedRange.getFirstRow() + 1;
                    int colspan = mergedRange.getLastColumn() - mergedRange.getFirstColumn() + 1;
                    if (rowspan > 1) attrs.put("rowspan", String.valueOf(rowspan));
                    if (colspan > 1) attrs.put("colspan", String.valueOf(colspan));
                }

                // Write cell
                html.append("<td");
                for (Map.Entry<String, String> entry : attrs.entrySet()) {
                    html.append(" ").append(entry.getKey()).append("=\"").append(entry.getValue()).append("\"");
                }
                html.append(">");

                // Format value with appropriate direction
                html.append(formatEnhancedCellValue(value, isPersian));
                html.append("</td>");
            }

            html.append("</tr>\n");
        }

        html.append("</table>\n");
        html.append("</div>\n");
        html.append("</div>\n");

        return html.toString();
    }

    private static String getEnhancedCellValue(Cell cell) {
        if (cell == null) return "";

        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return formatDate(cell.getDateCellValue());
                    }
                    double num = cell.getNumericCellValue();
                    if (num == (long) num) {
                        return String.valueOf((long) num);
                    }
                    return String.valueOf(num);
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        return getEnhancedCellValue(cell.getCachedFormulaResultType());
                    } catch (Exception e) {
                        return cell.getCellFormula();
                    }
                case BLANK:
                default:
                    return "";
            }
        } catch (Exception e) {
            return "[Error]";
        }
    }

    private static String getEnhancedCellValue(CellType type) {
        return "";
    }

    private static String formatDate(Date date) {
        // Simple date formatting
        return date.toString();
    }

    private static boolean containsPersian(String text) {
        if (text == null || text.isEmpty()) return false;
        return PERSIAN_PATTERN.matcher(text).find();
    }

    private static boolean isHeaderCell(int rowNum, int colNum, String value) {
        if (rowNum == 0) return true;
        if (value == null || value.isEmpty()) return false;

        // Check if value is in Persian headers set
        if (PERSIAN_HEADERS.contains(value)) return true;

        // Check if value looks like a header
        String lower = value.toLowerCase();
        return lower.matches(".*(id|شناسه|name|نام|title|عنوان|date|تاریخ|number|شماره|code|کد).*");
    }

    private static String buildCellClass(boolean isHeader, boolean isPersian, boolean isMerged, String value) {
        List<String> classes = new ArrayList<>();

        if (isHeader) {
            classes.add("header-cell");
        } else {
            classes.add("data-cell");
        }

        if (isPersian) {
            classes.add("persian-text");
        }

        if (isMerged) {
            classes.add("merged-cell");
        }

        // Add status class if applicable
        if (value != null) {
            String lower = value.toLowerCase();
            if (lower.equals("pass") || lower.equals("passed")) {
                classes.add("status-pass");
            } else if (lower.equals("fail") || lower.equals("failed")) {
                classes.add("status-fail");
            }
        }

        return String.join(" ", classes);
    }

    private static String formatEnhancedCellValue(String value, boolean isPersian) {
        if (value == null || value.isEmpty()) {
            return "<span class=\"empty\">�</span>";
        }

        String escaped = escapeHtml(value);
        escaped = escaped.replace("\n", "<br>");

        if (isPersian) {
            return "<span dir=\"rtl\">" + escaped + "</span>";
        }
        return escaped;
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
        for (CellRangeAddress range : sheet.getMergedRegions()) {
            maxCols = Math.max(maxCols, range.getLastColumn() + 1);
        }
        return Math.max(maxCols, 1);
    }

    private static String getEnhancedCss() {
        return """
        <style>
            * {
                box-sizing: border-box;
            }
            
            body {
                font-family: 'Tahoma', 'Segoe UI', 'Arial', sans-serif;
                margin: 0;
                padding: 20px;
                background: #f0f2f5;
                color: #1a1a2e;
            }
            
            .main-header {
                text-align: center;
                padding: 20px;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                border-radius: 12px;
                color: white;
                margin-bottom: 30px;
                box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            }
            
            .main-header h1 {
                margin: 0;
                font-size: 28px;
                font-weight: 300;
            }
            
            .main-header .timestamp {
                margin: 5px 0 0 0;
                font-size: 14px;
                opacity: 0.9;
            }
            
            .sheet-nav {
                background: white;
                padding: 12px 20px;
                border-radius: 8px;
                margin-bottom: 20px;
                box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                text-align: center;
            }
            
            .sheet-nav a {
                color: #4a4a8a;
                text-decoration: none;
                margin: 0 8px;
                padding: 4px 12px;
                border-radius: 4px;
                transition: background 0.2s;
            }
            
            .sheet-nav a:hover {
                background: #e8e8ff;
            }
            
            .sheet-container {
                background: white;
                border-radius: 12px;
                margin-bottom: 30px;
                overflow: hidden;
                box-shadow: 0 2px 8px rgba(0,0,0,0.08);
            }
            
            .sheet-header {
                padding: 16px 24px;
                background: #f8f9fa;
                border-bottom: 2px solid #e9ecef;
                display: flex;
                justify-content: space-between;
                align-items: center;
                flex-wrap: wrap;
            }
            
            .sheet-header h2 {
                margin: 0;
                font-size: 20px;
                color: #2d3436;
            }
            
            .sheet-info {
                color: #636e72;
                font-size: 13px;
            }
            
            .table-wrapper {
                padding: 16px;
                overflow-x: auto;
            }
            
            .excel-table {
                width: 100%;
                border-collapse: collapse;
                font-size: 13px;
                min-width: 600px;
            }
            
            .excel-table th, .excel-table td {
                border: 1px solid #dfe6e9;
                padding: 8px 12px;
                text-align: left;
                vertical-align: middle;
                max-width: 400px;
                word-wrap: break-word;
            }
            
            .excel-table .header-cell {
                background: #2d3436;
                color: white;
                font-weight: 600;
                white-space: nowrap;
            }
            
            .excel-table .data-cell {
                background: white;
            }
            
            .excel-table .persian-text {
                font-family: 'Tahoma', 'Arial', sans-serif;
            }
            
            .excel-table .persian-text[dir="rtl"] {
                text-align: right;
            }
            
            .excel-table .merged-cell {
                background: #f0f4ff;
            }
            
            .excel-table .status-pass {
                color: #00b894;
                font-weight: bold;
            }
            
            .excel-table .status-fail {
                color: #e17055;
                font-weight: bold;
            }
            
            .excel-table tr:nth-child(even) .data-cell {
                background: #fafafa;
            }
            
            .excel-table tr:hover .data-cell {
                background: #f0f4ff;
            }
            
            .excel-table .empty {
                color: #b2bec3;
                font-size: 12px;
            }
            
            .excel-table td[data-rtl="true"] {
                direction: rtl;
                text-align: right;
            }
            
            .excel-table td[data-rtl="false"] {
                direction: ltr;
                text-align: left;
            }
            
            @media (max-width: 768px) {
                body { padding: 10px; }
                .main-header h1 { font-size: 20px; }
                .sheet-header { flex-direction: column; align-items: flex-start; gap: 8px; }
                .excel-table { font-size: 12px; }
                .excel-table th, .excel-table td { padding: 4px 6px; }
            }
            
            @media print {
                body { background: white; padding: 0; }
                .main-header { background: #2d3436 !important; }
                .sheet-container { box-shadow: none; border: 1px solid #ddd; }
                .table-wrapper { padding: 0; }
                .sheet-nav { display: none; }
            }
        </style>
        """;
    }

    private static String getEnhancedScript() {
        return """
        <script>
            function detectRTL(text) {
                if (!text) return false;
                // Persian/Arabic/Urdu unicode ranges
                return /[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF\\uFB50-\\uFDFF\\uFE70-\\uFEFF]/.test(text);
            }
            
            function setCellDirection() {
                document.querySelectorAll('.excel-table td, .excel-table th').forEach(cell => {
                    const text = cell.textContent.trim();
                    if (text && detectRTL(text)) {
                        cell.setAttribute('data-rtl', 'true');
                        cell.style.direction = 'rtl';
                        cell.style.textAlign = 'right';
                    }
                });
            }
            
            function addTableControls() {
                document.querySelectorAll('.table-wrapper').forEach(wrapper => {
                    const table = wrapper.querySelector('table');
                    if (table) {
                        const controls = document.createElement('div');
                        controls.className = 'table-controls';
                        controls.style.cssText = 'margin-bottom: 8px; font-size: 12px; color: #636e72;';
                        controls.innerHTML = `
                            <span>Rows: ${table.querySelectorAll('tr').length}</span>
                            <span style="margin-left: 12px;">Columns: ${table.querySelectorAll('tr:first-child td, tr:first-child th').length}</span>
                        `;
                        wrapper.insertBefore(controls, table);
                    }
                });
            }
            
            document.addEventListener('DOMContentLoaded', function() {
                setCellDirection();
                addTableControls();
            });
        </script>
        """;
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}