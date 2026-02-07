package api.utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;


 // Utility helpers for reading Excel test data.
 
public class ExcelUtils {

   
    // Basic cell -> String helper
 
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC: return (DateUtil.isCellDateFormatted(cell))
                    ? cell.getDateCellValue().toString()
                    : formatNumeric(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default:      return "";
        }
    }

    private static String formatNumeric(double d) {
        long l = (long) d;
        return (d == l) ? String.valueOf(l) : String.valueOf(d);
    }

    
    // Get row by key (sheetName, keyColumn, keyValue)
    
    public static Map<String,String> getRowDataByKey(String sheetName, String keyColumn, String keyValue, String filePath) {
        Map<String,String> out = new LinkedHashMap<>();
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheet(sheetName);
            if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName + " in " + filePath);

            Row header = sheet.getRow(0);
            if (header == null) throw new RuntimeException("Header missing in sheet: " + sheetName);

            int keyIdx = -1;
            Map<Integer,String> headers = new LinkedHashMap<>();
            for (int c=0; c<header.getLastCellNum(); c++) {
                Cell hc = header.getCell(c);
                String name = hc==null?"":hc.getStringCellValue().trim();
                headers.put(c, name);
                if (name.equalsIgnoreCase(keyColumn)) keyIdx = c;
            }
            if (keyIdx < 0) throw new RuntimeException("Key column '"+keyColumn+"' not found in sheet: " + sheetName);

            for (int r=1; r<=sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Cell kc = row.getCell(keyIdx);
                if (kc == null) continue;
                String val = getCellValue(kc);
                if (val.equalsIgnoreCase(keyValue)) {
                    for (Map.Entry<Integer,String> e : headers.entrySet()) {
                        Cell cell = row.getCell(e.getKey());
                        out.put(e.getValue(), getCellValue(cell));
                    }
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file: " + filePath, e);
        }
        return out;
    }

  
    // All rows from ONE sheet → List<Map>
    
    public static List<Map<String,String>> getAllTestData(String sheetName, String filePath) {
        List<Map<String,String>> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheet(sheetName);
            if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName + " in " + filePath);
            Row header = sheet.getRow(0);
            if (header == null) throw new RuntimeException("Header missing in sheet: " + sheetName);

            List<String> headers = new ArrayList<>();
            for (int c=0; c<header.getLastCellNum(); c++) {
                Cell hc = header.getCell(c);
                headers.add(hc==null?"":hc.getStringCellValue().trim());
            }

            for (int r=1; r<=sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r); if (row==null) continue;
                Map<String,String> rowMap = new LinkedHashMap<>();
                boolean allBlank = true;
                for (int c=0; c<headers.size(); c++) {
                    Cell cell = row.getCell(c);
                    String val = getCellValue(cell);
                    if (!val.isEmpty()) allBlank=false;
                    rowMap.put(headers.get(c), val);
                }
                if (!allBlank) list.add(rowMap);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file: " + filePath, e);
        }
        return list;
    }

  
    // Load & merge multiple sheets from same file
  
    public static List<Map<String,String>> getAllTestDataFromSheets(String filePath, String... sheetNames) {
        List<Map<String,String>> merged = new ArrayList<>();
        if (sheetNames == null || sheetNames.length == 0) return merged;
        for (String s : sheetNames) {
            merged.addAll(getAllTestData(s, filePath));
        }
        return merged;
    }
    
    
    
    public static List<Map<String, String>> getTestData(String sheetName) {
        String filePath = System.getProperty("user.dir") + "/testdata/TestData.xlsx";
        return getAllTestData(sheetName, filePath);
    }
}