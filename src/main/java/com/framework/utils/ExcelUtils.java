package com.framework.utils;

import com.framework.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * ExcelUtils — Apache POI Excel Reader for Data-Driven Testing
 *
 * Features:
 *  - Read entire sheet as List<Map<String, String>> (header → value mapping)
 *  - Read specific row by row index or by key-value search
 *  - Handles String, Numeric, Boolean, Formula, and Blank cell types
 *  - Thread-safe (opens/closes file per call — no shared state)
 *
 * Excel file structure:
 *   Row 0: Headers  (e.g., "username", "password", "expectedResult")
 *   Row 1+: Data rows
 *
 * Usage:
 *   List<Map<String,String>> data = ExcelUtils.getSheetData("LoginData");
 *   String password = data.get(0).get("password");
 */
public final class ExcelUtils {

    private static final Logger log = LogManager.getLogger(ExcelUtils.class);

    private ExcelUtils() {}

    // ── Primary API ───────────────────────────────────────────────────────────

    /**
     * Reads all data rows from the specified sheet.
     * Returns list of maps where key = column header, value = cell value.
     *
     * @param sheetName Name of the Excel sheet (tab)
     * @return List of row-maps, empty list if sheet has no data rows
     */
    public static List<Map<String, String>> getSheetData(String sheetName) {
        return getSheetData(FrameworkConstants.EXCEL_FILE_PATH, sheetName);
    }

    /**
     * Overload: Reads from a specified file path.
     */
    public static List<Map<String, String>> getSheetData(String filePath, String sheetName) {
        List<Map<String, String>> sheetData = new ArrayList<>();

        log.info("Reading Excel sheet: '{}' from: {}", sheetName, filePath);

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException(
                    "Sheet '" + sheetName + "' not found in " + filePath +
                    ". Available sheets: " + getAvailableSheets(workbook)
                );
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                log.warn("Sheet '{}' has no header row. Returning empty list.", sheetName);
                return sheetData;
            }

            // Extract column headers from row 0
            List<String> headers = extractHeaders(headerRow);
            log.debug("Headers found in '{}': {}", sheetName, headers);

            // Extract data rows (row 1 onwards)
            int lastRowIndex = sheet.getLastRowNum();
            for (int rowIndex = 1; rowIndex <= lastRowIndex; rowIndex++) {
                Row dataRow = sheet.getRow(rowIndex);
                if (dataRow == null || isRowEmpty(dataRow)) continue;

                Map<String, String> rowMap = new LinkedHashMap<>();
                for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                    Cell cell = dataRow.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowMap.put(headers.get(colIndex), getCellValueAsString(cell));
                }
                sheetData.add(rowMap);
            }

            log.info("Read {} data rows from sheet '{}'", sheetData.size(), sheetName);
            return sheetData;

        } catch (IOException e) {
            throw new RuntimeException("Cannot read Excel file: " + filePath, e);
        }
    }

    /**
     * Get a specific row by 0-based data index (excludes header row).
     * e.g., getRow("LoginData", 0) returns the first data row.
     */
    public static Map<String, String> getRow(String sheetName, int dataRowIndex) {
        List<Map<String, String>> allRows = getSheetData(sheetName);
        if (dataRowIndex >= allRows.size()) {
            throw new IndexOutOfBoundsException(
                "Row index " + dataRowIndex + " does not exist in sheet '" + sheetName +
                "'. Total data rows: " + allRows.size()
            );
        }
        return allRows.get(dataRowIndex);
    }

    /**
     * Find the first row where a specific column matches a given value.
     * e.g., getRowByKey("LoginData", "username", "standard_user")
     */
    public static Map<String, String> getRowByKey(String sheetName, String columnKey, String columnValue) {
        return getSheetData(sheetName).stream()
            .filter(row -> columnValue.equalsIgnoreCase(row.get(columnKey)))
            .findFirst()
            .orElseThrow(() -> new RuntimeException(
                "No row found where '" + columnKey + "' = '" + columnValue +
                "' in sheet: " + sheetName
            ));
    }

    /**
     * Get a single cell value by sheet, column header, and row index.
     */
    public static String getCellData(String sheetName, String columnHeader, int dataRowIndex) {
        return getRow(sheetName, dataRowIndex).getOrDefault(columnHeader, "");
    }

    /**
     * Convert sheet data to Object[][] for TestNG @DataProvider.
     */
    public static Object[][] getDataForTestNG(String sheetName) {
        List<Map<String, String>> rows = getSheetData(sheetName);
        Object[][] result = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            result[i][0] = rows.get(i);
        }
        return result;
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private static List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        int lastCellNum = headerRow.getLastCellNum();
        for (int i = 0; i < lastCellNum; i++) {
            Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String header = getCellValueAsString(cell).trim();
            if (!header.isEmpty()) {
                headers.add(header);
            }
        }
        return headers;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                // Distinguish between date and plain numeric
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toString();
                }
                // Remove trailing .0 for whole numbers
                double numVal = cell.getNumericCellValue();
                yield (numVal == Math.floor(numVal)) ?
                    String.valueOf((long) numVal) :
                    String.valueOf(numVal);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                FormulaEvaluator evaluator = cell.getSheet().getWorkbook()
                    .getCreationHelper().createFormulaEvaluator();
                CellValue evaluated = evaluator.evaluate(cell);
                yield switch (evaluated.getCellType()) {
                    case STRING  -> evaluated.getStringValue().trim();
                    case NUMERIC -> String.valueOf((long) evaluated.getNumberValue());
                    case BOOLEAN -> String.valueOf(evaluated.getBooleanValue());
                    default      -> "";
                };
            }
            case BLANK, ERROR, _NONE -> "";
        };
    }

    private static boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    private static List<String> getAvailableSheets(Workbook workbook) {
        List<String> sheets = new ArrayList<>();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            sheets.add(workbook.getSheetName(i));
        }
        return sheets;
    }
}
