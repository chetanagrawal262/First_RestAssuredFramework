package api.utilities;

import io.restassured.response.Response;
import reporting.ExtentReportManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import api.payload.AgreementCustom;
import api.payload.AgreementCustomFields;
import api.payload.Project.CustomField;


public class CommonHelper {

    //Generic Blank Row Utility
    public static boolean isBlankRow(Map<String, String> row, String... keysToCheck) {
        if (row == null) return true;
        for (String key : keysToCheck) {
            String v = row.get(key);
            if (v != null && !v.trim().isEmpty()) return false;
        }
        return true;
    }

 //auto generate extID only when Excel contains NA
    public static String RandomExtId(String extIdValue) {
        if (extIdValue == null) return "";

        String v = extIdValue.trim();

        // Blank - keep blank (means new record)
        if (v.isEmpty()) return "";

        // NA - auto-generate new extID
        if (v.equalsIgnoreCase("NA")) {
            return "AUTO_" + System.currentTimeMillis();
        }

        // Use the value from Excel
        return v;
    }

    public static int RandomId(String idValue) {
        if (idValue == null) return 0;

        String v = idValue.trim();
        if (v.isEmpty()) return 0;  // blank - new record

        if (v.equalsIgnoreCase("NA")) {
            return (int) (System.currentTimeMillis() % 100000); // generate unique ID
        }

        return parseIntSafe(v, 0);
    } 
    
    
    
    //  Row-Specific Blank Checks 
    public static boolean isBlankProjectContactRow(Map<String, String> row) {
        return isBlankRow(row, "entityID", "extEntityID", "vendorNumber");
    }

    public static boolean isBlankProjectAddressRow(Map<String, String> row) {
        return isBlankRow(row, "addressId", "addressLine1", "city");
    }

    public static boolean isBlankAddProjectRow(Map<String, String> row) {
        return isBlankRow(row, "projectId", "extProjectId", "projectName", "projectType",
                "scenario", "scenarioName", "Scenario");
    }

    public static boolean isBlankProjectMilestoneRow(Map<String, String> row) {
        return isBlankRow(row, "milestoneID", "milestoneName", "milestoneDate");
    }

    public static boolean isBlankProjectMilestoneDateRow(Map<String, String> row) {
        return isBlankRow(row, "milestoneID", "extMilestoneID", "milestoneDateName");
    }

    public static boolean isBlankProjectStateCountyRow(Map<String, String> row) {
        return isBlankRow(row, "stateCountyID", "projectState", "projectCounty");
    }
    public static boolean isBlankCreatePeriodRow(Map<String, String> row) {
        return isBlankRow(row, "periodTypeId", "year", "periodStartDate");
    }
    public static boolean isBlankCreateRevenueRow(Map<String, String> row) {
        return isBlankRow(row, "revenueDataID", "extRevenueDataID", "dataMonthYear", "turbineClass", "mermWh", "salesRevenue","recRevenue", "bilateralTradeRevenue");
 
    }
    public static boolean isBlankProductionDataRow(Map<String, String> row) {
        return isBlankRow(row, "dateMonthYear", "production");
    }
    public static boolean isBlankCreateDocumentRow(Map<String, String> row) {
        return isBlankRow(row, "projectDocumentID", "extProjectDocumentID");
    }
    public static boolean isBlankCreateNoteRow(Map<String, String> row) {
        return isBlankRow(row, "projectNoteID", "extProjectNoteID");
    }
    
    // Safe Parsers 
    public static int parseIntSafe(String s) {
        return parseIntSafe(s, 0);
    }

    public static int parseIntSafe(String s, int def) {
        try {
            return (s == null || s.trim().isEmpty()) ? def : Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    //  Value Getters 
    public static boolean hasValue(Map<String, String> row, String key) {
        String v = row.get(key);
        return v != null && !v.trim().isEmpty();
    }

    public static String get(Map<String, String> row, String key) {
        String v = row.get(key);
        return v == null ? "" : v.trim();
    }

    // Aliases for consistency with test classes
    public static String getValue(Map<String, String> row, String key) {
        return get(row, key);
    }

    //  Scenario Label
    public static String scenarioLabel(Map<String, String> data) {
        String s = get(data, "scenario");
        if (s.isEmpty()) s = get(data, "scenarioName");
        if (s.isEmpty()) s = get(data, "Scenario");
        return s.isEmpty() ? "(unnamed)" : s;
    }

    // Alias for scenarioLabel
    public static String getScenarioLabel(Map<String, String> data) {
        return scenarioLabel(data);
    }

    //  JSON Helpers 
    public static String safeJsonString(Response resp, String path) {
        try {
            Object val = resp.jsonPath().get(path);
            return val == null ? null : String.valueOf(val);
        } catch (Exception e) {
            return null;
        }
    }
    public static double parseDoubleSafe(String value) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return 0.0;
            }
            value = value.replace(",", "").trim();
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }
    public static boolean containsErrorMessage(Response resp, String expectedMessage) {
        try {
            List<String> errors = resp.jsonPath().getList("errors");
            if (errors != null && errors.stream().anyMatch(
                    e -> e != null && e.contains(expectedMessage))) {
                return true;
            }

            String msg = safeJsonString(resp, "error");
            if (msg != null && msg.contains(expectedMessage)) return true;

            msg = safeJsonString(resp, "detail");
            return msg != null && msg.contains(expectedMessage);

        } catch (Exception e) {
            return false;
        }
    }

    //  ID Extraction
    public static String extractContactId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectContactID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }

    public static String extractMilestoneId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectMilestoneID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
    public static List<AgreementCustomFields> buildCustomFields(
            Map<String, String> data) {

        List<AgreementCustomFields> list = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {

            String nameKey = "customField" + i + "_name";
            String valueKey = "customField" + i + "_value";

            String name = get(data, nameKey);
            String value = get(data, valueKey);

            if (!name.isEmpty()) {
                list.add(new AgreementCustomFields(name, value));
            }
        }
        return list;
    }
    
    
    
    
    //GET helpers
    public static void assertField(Response resp, String path, String expected) {
        if (expected == null || expected.trim().isEmpty()) return;
        String actual = safeJsonString(resp, path);
        Assert.assertEquals(actual, expected, "Mismatch at path: " + path);
        ExtentReportManager.logPassDetails(path + " validated: " + actual);
    }

    

    
    
}
