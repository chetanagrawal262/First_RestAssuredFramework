package api.utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;


 // Reads BaseURL by Env (SUPPORT/QA/UAT etc.) from EnvironmentConfig.xlsx.

public class EnvironmentReader {

    public static String getBaseURLByEnv(String env, String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet("Environments");
            if (sheet == null) {
                sheet = workbook.getSheetAt(0); // fallback first sheet
            }

            // Header lookup
            Row header = sheet.getRow(0);
            if (header == null) throw new RuntimeException("Header row missing in EnvironmentConfig: " + filePath);

            int envCol = -1;
            int urlCol = -1;
            for (int i = 0; i < header.getLastCellNum(); i++) {
                Cell c = header.getCell(i);
                if (c == null) continue;
                String h = c.getStringCellValue().trim();
                if (h.equalsIgnoreCase("Env") || h.equalsIgnoreCase("Environment") || h.equalsIgnoreCase("clientEnv")) envCol = i;
                if (h.equalsIgnoreCase("BaseURL") || h.equalsIgnoreCase("baseUrl") || h.equalsIgnoreCase("URL")) urlCol = i;
            }
            if (envCol < 0 || urlCol < 0) {
                throw new RuntimeException("Env or BaseURL column not found in EnvironmentConfig: " + filePath);
            }

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Cell envCell = row.getCell(envCol);
                Cell urlCell = row.getCell(urlCol);
                if (envCell == null || urlCell == null) continue;
                String envVal = envCell.getStringCellValue().trim();
                if (envVal.equalsIgnoreCase(env)) {
                    return urlCell.getStringCellValue().trim();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read EnvironmentConfig: " + filePath, e);
        }
        throw new RuntimeException("Base URL not found for Env: " + env + " in file: " + filePath);
    }
}
