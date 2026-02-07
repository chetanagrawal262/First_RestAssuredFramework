package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectStateCounty;
import api.tests.BaseTest;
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
public class POST_ProjectStateCountyTest extends BaseTest {

    private static final String SHEET_NAME = "ProjectStateCounty";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestProjectId;

    @DataProvider(name = "createProjectStateCountyData")
    public Iterator<Object[]> createProjectStateCountyData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankProjectStateCountyRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "createProjectStateCountyData")
    public void createProjectStateCounty(Map<String, String> data) {

        String label = CommonHelper.getScenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // --- Build payload ---
        ProjectStateCounty payload = new ProjectStateCounty();
        payload.setStateCountyID(CommonHelper.parseIntSafe(data.get("stateCountyID")));
        payload.setExtStateCountyID(data.get("extStateCountyID"));
        payload.setProjectState(data.get("projectState"));
        payload.setProjectCounty(data.get("projectCounty"));
        payload.setStateCountyAbbreviation(data.get("stateCountyAbbreviation"));
        payload.setStateCountyOrder(CommonHelper.parseIntSafe(data.get("stateCountyOrder")));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.getValue(data, "expectedMessage");
        String assertId = CommonHelper.getValue(data, "assertId");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // --- API Call ---
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);
        Response resp = ProjectEndPoints.ProjectStateCounty(projectId, payload, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // --- Validate message ---
            if (!expectedMessage.isEmpty()) {
                String actual;

                if (expectedStatus < 400) {
                    actual = CommonHelper.safeJsonString(resp, "result.message");
                } else {
                    actual = CommonHelper.safeJsonString(resp, "error");
                    if (actual == null || actual.trim().isEmpty()) {
                        actual = CommonHelper.safeJsonString(resp, "detail");
                    }
                }

                boolean found = CommonHelper.containsErrorMessage(resp, expectedMessage);
                Assert.assertTrue(found, "Expected message not found: " + expectedMessage);
                ExtentReportManager.logPassDetails("Message validated: " + actual);
            }

            // --- Validate Unique ID ---
            if (expectedStatus < 400 && assertId.equalsIgnoreCase("Y")) {
                String uid = CommonHelper.safeJsonString(resp, "result.irthUniqueId");
                Assert.assertTrue(uid != null && !uid.trim().isEmpty(),
                        "Expected non-blank result.irthUniqueId.");
                latestProjectId = uid;
                ExtentReportManager.logPassDetails("irthUniqueId validated and stored: " + uid);
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
