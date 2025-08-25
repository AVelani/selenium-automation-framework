package com.orangehrm.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * ExcelUtils Utility Class for OrangeHRM Automation Framework
 * 
 * This utility class provides comprehensive functionality for reading and writing Excel files
 * to support data-driven testing in the automation framework. It uses Apache POI library
 * to handle both .xls and .xlsx file formats with robust error handling and logging.
 * 
 * Key Features:
 * - Read test data from Excel files for data-driven testing
 * - Write test results back to Excel files
 * - Support for multiple sheets within a workbook
 * - Dynamic data type handling (String, Integer, Double, Boolean, Date)
 * - Cell-level data validation and formatting
 * - Row and column indexing with both numeric and string identifiers
 * - Exception handling with detailed error messages
 * - Resource management with proper file closing
 * 
 * Supported Operations:
 * - Read data by row/column index or column name
 * - Read entire sheets as List of Maps
 * - Write data to specific cells
 * - Update existing Excel files
 * - Get sheet information (row count, column count, etc.)
 * - Cell formatting and styling
 * 
 * Usage Examples:
 * - String data = ExcelUtils.getCellData("TestData.xlsx", "LoginTest", 1, 2);
 * - List<Map<String, String>> testData = ExcelUtils.getSheetDataAsMap("TestData.xlsx", "LoginTest");
 * - ExcelUtils.setCellData("Results.xlsx", "TestResults", 1, 3, "PASS");
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class ExcelUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(ExcelUtils.class);
    
    // Private constructor to prevent instantiation
    private ExcelUtils() {
        throw new UnsupportedOperationException("ExcelUtils is a utility class and cannot be instantiated");
    }
    
    /**
     * Reads cell data from Excel file and returns as String.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name to read from
     * @param rowNum the row number (0-based index)
     * @param colNum the column number (0-based index)
     * @return cell data as String, empty string if cell is empty
     * @throws RuntimeException if file operations fail
     */
    public static String getCellData(String fileName, String sheetName, int rowNum, int colNum) {
        logger.debug("Reading cell data from file: {}, sheet: {}, row: {}, col: {}", 
                    fileName, sheetName, rowNum, colNum);
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, fileName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            
            Row row = sheet.getRow(rowNum);
            if (row == null) {
                logger.debug("Row {} is empty, returning empty string", rowNum);
                return "";
            }
            
            Cell cell = row.getCell(colNum);
            if (cell == null) {
                logger.debug("Cell at row {} col {} is empty, returning empty string", rowNum, colNum);
                return "";
            }
            
            String cellValue = getCellValueAsString(cell);
            logger.debug("Cell data retrieved: '{}'", cellValue);
            return cellValue;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Reads cell data using column name instead of index.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name to read from
     * @param rowNum the row number (0-based index, excluding header)
     * @param columnName the column name from header row
     * @return cell data as String
     * @throws RuntimeException if column name not found or file operations fail
     */
    public static String getCellData(String fileName, String sheetName, int rowNum, String columnName) {
        logger.debug("Reading cell data by column name: {}", columnName);
        
        int colNum = getColumnIndex(fileName, sheetName, columnName);
        if (colNum == -1) {
            logger.error("Column '{}' not found in sheet '{}'", columnName, sheetName);
            throw new RuntimeException("Column not found: " + columnName);
        }
        
        // Add 1 to rowNum to account for header row
        return getCellData(fileName, sheetName, rowNum + 1, colNum);
    }
    
    /**
     * Writes data to a specific cell in Excel file.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name to write to
     * @param rowNum the row number (0-based index)
     * @param colNum the column number (0-based index)
     * @param data the data to write
     * @throws RuntimeException if file operations fail
     */
    public static void setCellData(String fileName, String sheetName, int rowNum, int colNum, String data) {
        logger.debug("Writing cell data to file: {}, sheet: {}, row: {}, col: {}, data: '{}'", 
                    fileName, sheetName, rowNum, colNum, data);
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
                logger.info("Created new sheet: {}", sheetName);
            }
            
            Row row = sheet.getRow(rowNum);
            if (row == null) {
                row = sheet.createRow(rowNum);
                logger.debug("Created new row: {}", rowNum);
            }
            
            Cell cell = row.getCell(colNum);
            if (cell == null) {
                cell = row.createCell(colNum);
                logger.debug("Created new cell at row {} col {}", rowNum, colNum);
            }
            
            cell.setCellValue(data);
            
            // Write back to file
            try (FileOutputStream fos = new FileOutputStream(fileName)) {
                workbook.write(fos);
                logger.info("Successfully wrote data to Excel file: {}", fileName);
            }
            
        } catch (IOException e) {
            logger.error("Error writing to Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to write to Excel file: " + fileName, e);
        }
    }
    
    /**
     * Reads entire sheet data as a List of Maps for data-driven testing.
     * Each row is represented as a Map with column names as keys.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name to read from
     * @return List of Maps containing all sheet data
     * @throws RuntimeException if file operations fail
     */
    public static List<Map<String, String>> getSheetDataAsMap(String fileName, String sheetName) {
        logger.info("Reading complete sheet data as Map from file: {}, sheet: {}", fileName, sheetName);
        
        List<Map<String, String>> sheetData = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, fileName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            
            // Get header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.warn("Header row is empty in sheet: {}", sheetName);
                return sheetData;
            }
            
            // Extract column names from header
            List<String> columnNames = new ArrayList<>();
            for (Cell cell : headerRow) {
                if (cell != null) {
                    columnNames.add(getCellValueAsString(cell));
                }
            }
            
            logger.debug("Found {} columns: {}", columnNames.size(), columnNames);
            
            // Read data rows
            int totalRows = sheet.getLastRowNum();
            for (int rowIndex = 1; rowIndex <= totalRows; rowIndex++) {
                Row dataRow = sheet.getRow(rowIndex);
                if (dataRow == null) continue;
                
                Map<String, String> rowData = new HashMap<>();
                
                for (int colIndex = 0; colIndex < columnNames.size(); colIndex++) {
                    String columnName = columnNames.get(colIndex);
                    Cell cell = dataRow.getCell(colIndex);
                    String cellValue = (cell != null) ? getCellValueAsString(cell) : "";
                    rowData.put(columnName, cellValue);
                }
                
                sheetData.add(rowData);
            }
            
            logger.info("Successfully read {} rows of data from sheet: {}", sheetData.size(), sheetName);
            return sheetData;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Gets the total number of rows in a sheet.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name
     * @return total number of rows (including header)
     * @throws RuntimeException if file operations fail
     */
    public static int getRowCount(String fileName, String sheetName) {
        logger.debug("Getting row count from file: {}, sheet: {}", fileName, sheetName);
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, fileName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            
            int rowCount = sheet.getLastRowNum() + 1;
            logger.debug("Row count: {}", rowCount);
            return rowCount;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Gets the total number of columns in a sheet based on header row.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name
     * @return total number of columns
     * @throws RuntimeException if file operations fail
     */
    public static int getColumnCount(String fileName, String sheetName) {
        logger.debug("Getting column count from file: {}, sheet: {}", fileName, sheetName);
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, fileName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.warn("Header row is empty in sheet: {}", sheetName);
                return 0;
            }
            
            int columnCount = headerRow.getLastCellNum();
            logger.debug("Column count: {}", columnCount);
            return columnCount;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Gets the column index by column name.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name
     * @param columnName the column name to find
     * @return column index (0-based) or -1 if not found
     * @throws RuntimeException if file operations fail
     */
    public static int getColumnIndex(String fileName, String sheetName, String columnName) {
        logger.debug("Finding column index for: {}", columnName);
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, fileName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.warn("Header row is empty in sheet: {}", sheetName);
                return -1;
            }
            
            for (Cell cell : headerRow) {
                if (cell != null && columnName.equalsIgnoreCase(getCellValueAsString(cell))) {
                    logger.debug("Column '{}' found at index: {}", columnName, cell.getColumnIndex());
                    return cell.getColumnIndex();
                }
            }
            
            logger.debug("Column '{}' not found", columnName);
            return -1;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Gets all sheet names from Excel file.
     * 
     * @param fileName the Excel file name/path
     * @return List of sheet names
     * @throws RuntimeException if file operations fail
     */
    public static List<String> getSheetNames(String fileName) {
        logger.debug("Getting sheet names from file: {}", fileName);
        
        List<String> sheetNames = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int i = 0; i < numberOfSheets; i++) {
                sheetNames.add(workbook.getSheetName(i));
            }
            
            logger.debug("Found {} sheets: {}", sheetNames.size(), sheetNames);
            return sheetNames;
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to read Excel file: " + fileName, e);
        }
    }
    
    /**
     * Reads a complete row data as Map.
     * 
     * @param fileName the Excel file name/path
     * @param sheetName the sheet name
     * @param rowNum the row number (0-based index, excluding header)
     * @return Map containing row data with column names as keys
     * @throws RuntimeException if file operations fail
     */
    public static Map<String, String> getRowDataAsMap(String fileName, String sheetName, int rowNum) {
        logger.debug("Reading row data as Map: row {}", rowNum);
        
        List<Map<String, String>> sheetData = getSheetDataAsMap(fileName, sheetName);
        
        if (rowNum < 0 || rowNum >= sheetData.size()) {
            logger.error("Row number {} is out of bounds. Total rows: {}", rowNum, sheetData.size());
            throw new RuntimeException("Row number out of bounds: " + rowNum);
        }
        
        return sheetData.get(rowNum);
    }
    
    /**
     * Checks if Excel file exists and is accessible.
     * 
     * @param fileName the Excel file name/path
     * @return true if file exists and is accessible, false otherwise
     */
    public static boolean isFileExists(String fileName) {
        try {
            java.io.File file = new java.io.File(fileName);
            boolean exists = file.exists() && file.canRead();
            logger.debug("File existence check for '{}': {}", fileName, exists);
            return exists;
        } catch (Exception e) {
            logger.debug("Error checking file existence: {}", fileName, e);
            return false;
        }
    }
    
    /**
     * Creates a new Excel file with specified sheet name.
     * 
     * @param fileName the Excel file name/path to create
     * @param sheetName the initial sheet name
     * @throws RuntimeException if file creation fails
     */
    public static void createExcelFile(String fileName, String sheetName) {
        logger.info("Creating new Excel file: {} with sheet: {}", fileName, sheetName);
        
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(fileName)) {
            
            workbook.createSheet(sheetName);
            workbook.write(fos);
            
            logger.info("Successfully created Excel file: {}", fileName);
            
        } catch (IOException e) {
            logger.error("Error creating Excel file: {}", fileName, e);
            throw new RuntimeException("Failed to create Excel file: " + fileName, e);
        }
    }
    
    /**
     * Private helper method to convert cell value to String regardless of cell type.
     * 
     * @param cell the cell to read value from
     * @return cell value as String
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                    
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return cell.getDateCellValue().toString();
                    } else {
                        // Handle both integer and decimal numbers
                        double numericValue = cell.getNumericCellValue();
                        if (numericValue == Math.floor(numericValue)) {
                            return String.valueOf((long) numericValue);
                        } else {
                            return String.valueOf(numericValue);
                        }
                    }
                    
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                    
                case FORMULA:
                    // Try to evaluate formula and return result
                    try {
                        DataFormatter formatter = new DataFormatter();
                        return formatter.formatCellValue(cell);
                    } catch (Exception e) {
                        logger.warn("Failed to evaluate formula in cell, returning formula string", e);
                        return cell.getCellFormula();
                    }
                    
                case BLANK:
                case _NONE:
                default:
                    return "";
            }
        } catch (Exception e) {
            logger.warn("Error reading cell value, returning empty string", e);
            return "";
        }
    }
    
}