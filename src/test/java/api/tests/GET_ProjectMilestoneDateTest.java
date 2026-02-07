package api.tests;

import api.endpoints.ProjectEndPoints;
import api.tests.BaseTest;
import api.utilities.ExcelUtils;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import reporting.ExtentReportManager;
import reporting.Setup;
import api.utilities.CommonHelper;
import java.util.*;

@Listeners(Setup.class)
public class GET_ProjectMilestoneDateTest extends BaseTest {


private static final String SHEET_NAME = "GetProjectMilestoneDate";
private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

@DataProvider(name = "getProjectMilestoneData")
public Iterator<Object[]> getProjectMilestoneData() {
    List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
    List<Object[]> out = new ArrayList<>();
    for (Map<String, String> row : rows) {
        out.add(new Object[]{row});
    }
    return out.iterator();
}

@Test(dataProvider = "getProjectMilestoneData", dependsOnMethods = "api.tests.POST_ProjectMilestoneDateTest.createProjectMilestoneDate")
public void getProjectMilestoneDate(Map<String, String> data) {
    String label = CommonHelper.get(data, "scenario");
    ExtentReportManager.logInfoDetails("Scenario: " + label);

    String overrideId = CommonHelper.get(data, "milestoneID");
    String dynamicMilestoneId = POST_ProjectMilestoneDateTest.latestProjectMilestoneId;

    int milestoneId;
    if (!overrideId.isEmpty()) {
        try {
            milestoneId = Integer.parseInt(overrideId.trim());
            ExtentReportManager.logInfoDetails("Using override milestoneID from Excel: " + overrideId);
        } catch (NumberFormatException e) {
            ExtentReportManager.logFailureDetails("Invalid override milestoneID format: " + overrideId);
            Assert.fail("Invalid milestoneID format from Excel: " + overrideId);
            return;
        }
    } else if (dynamicMilestoneId != null && !dynamicMilestoneId.trim().isEmpty()) {
        try {
            milestoneId = Integer.parseInt(dynamicMilestoneId.trim());
            ExtentReportManager.logInfoDetails("Using dynamic milestoneID from POST: " + dynamicMilestoneId);
        } catch (NumberFormatException e) {
            ExtentReportManager.logFailureDetails("Invalid dynamic milestoneID format: " + dynamicMilestoneId);
            Assert.fail("Invalid milestoneID format from POST response: " + dynamicMilestoneId);
            return;
        }
    } else {
        ExtentReportManager.logFailureDetails("No valid milestoneID found to test.");
        Assert.fail("No milestoneID available for testing.");
        return;
    }

    int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
    String expectedMessage = CommonHelper.get(data, "expectedMessage");

    Response resp = ProjectEndPoints.GetProjectMilestoneDate(milestoneId, token, baseUrl);
    ExtentReportManager.logJson(resp.asPrettyString());

    try {
        // Validate status code
        resp.then().statusCode(expectedStatus);
        ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

        // Validate fields only for success case (200)
   
            
            if (expectedStatus == 200) {
            	CommonHelper.assertField(resp, "result.milestoneId", String.valueOf(milestoneId));
            	CommonHelper.assertField(resp, "result.extMilestoneId", data.get("extMilestoneId"));
            	CommonHelper.assertField(resp, "result.dateName", data.get("milestoneDateName"));
                assertDateField(resp, "result.expectedStartDate", data.get("milestoneExpectedStartDate"));
                assertDateField(resp, "result.expectedEndDate", data.get("milestoneExpectedEndDate"));
                assertDateField(resp, "result.actualStartDate", data.get("milestoneActualStartDate"));
                assertDateField(resp, "result.actualEndDate", data.get("milestoneActualEndDate"));
                CommonHelper.assertField(resp, "result.percentComplete", data.get("milestonePercentComplete"));
            
            
            
            ExtentReportManager.logPassDetails("All milestone fields validated successfully.");
        } else if (!expectedMessage.isEmpty()) {
            // For failure scenarios, validate message
            String actualMessage = CommonHelper.safeJsonString(resp, "message");
            Assert.assertTrue(
                    actualMessage != null && actualMessage.contains(expectedMessage),
                    "Expected message to contain '" + expectedMessage + "' but got '" + actualMessage + "'"
            );
            ExtentReportManager.logPassDetails("Error message validated successfully.");
        }

    } catch (AssertionError e) {
        ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
        throw e;
    }
}

// Helper Methods

private void assertDateField(Response resp, String jsonPath, String expectedDate) {
    Object rawVal = resp.jsonPath().get(jsonPath);
    String actual = rawVal == null ? null : rawVal.toString();

    if (actual != null && actual.contains("T")) {
        actual = actual.split("T")[0]; // Remove time portion
    }

    // Ensure both are non-null strings
    String expected = expectedDate == null ? "" : expectedDate.trim();
    String actualValue = actual == null ? "" : actual.trim();

    Assert.assertTrue(
            expected.equals(actualValue),
            "Mismatch for field: " + jsonPath + " | Expected: " + expected + " | Actual: " + actualValue
    );

    ExtentReportManager.logPassDetails(
            "Validated date field: " + jsonPath + " | Expected: " + expected + " | Actual: " + actualValue);
}







}
