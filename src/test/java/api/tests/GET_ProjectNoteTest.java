package api.tests;

import api.endpoints.ProjectEndPoints;
import api.tests.BaseTest;
import api.tests.POST_ProjectNoteTest;
import api.utilities.CommonHelper;
import api.utilities.ExcelUtils;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import reporting.ExtentReportManager;
import reporting.Setup;

import java.util.*;

@Listeners(Setup.class)
public class GET_ProjectNoteTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectNote";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectNoteData")
    public Iterator<Object[]> getProjectNoteData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "getProjectNoteData",
            dependsOnMethods = "api.tests.POST_ProjectNoteTest.CreateProjectNote")
    public void getProjectNote(Map<String, String> data) {

        String label = CommonHelper.get(data, "scenario");
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Fetch from Excel or POST Note
        String overrideNoteId = CommonHelper.get(data, "noteId");
        String dynamicNoteId = POST_ProjectNoteTest.latestNoteID;

        int noteId;
        if (!overrideNoteId.isEmpty()) {
            try {
                noteId = Integer.parseInt(overrideNoteId.trim());
                ExtentReportManager.logInfoDetails("Using override noteID: " + overrideNoteId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid override noteID format: " + overrideNoteId);
                Assert.fail("Invalid noteID format from Excel: " + overrideNoteId);
                return;
            }
        } else if (dynamicNoteId != null && !dynamicNoteId.trim().isEmpty()) {
            try {
                noteId = Integer.parseInt(dynamicNoteId.trim());
                ExtentReportManager.logInfoDetails("Using dynamic noteID from POST: " + dynamicNoteId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid dynamic noteID format: " + dynamicNoteId);
                Assert.fail("Invalid noteID format from POST response: " + dynamicNoteId);
                return;
            }
        } else {
            ExtentReportManager.logFailureDetails("No valid noteID found for test execution.");
            Assert.fail("No noteID available for testing.");
            return;
        }

        // Expected status / message
        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        Response resp = ProjectEndPoints.GetProjectNote(noteId, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (expectedStatus == 200) {

                
            	 assertDateField(resp, "result.activityDate", data.get("activityDate"));
                CommonHelper.assertField(resp, "result.categoryId", data.get("categoryId"));
                CommonHelper.assertField(resp, "result.priorityId", data.get("priorityId"));
                CommonHelper.assertField(resp, "result.notesText", data.get("notesText"));
                CommonHelper.assertField(resp, "result.createdById", data.get("createdById"));
                CommonHelper.assertField(resp, "result.lastUpdById", data.get("lastUpdById"));
                
                
                ExtentReportManager.logPassDetails("All project note fields validated successfully.");

            } else if (!expectedMessage.isEmpty()) {

                String actualMessage = CommonHelper.safeJsonString(resp, "message");
                Assert.assertTrue(
                        actualMessage != null && actualMessage.contains(expectedMessage),
                        "Expected message '" + expectedMessage + "' but found '" + actualMessage + "'"
                );

                ExtentReportManager.logPassDetails("Error message validated successfully.");
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
    
    
    
    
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
