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
public class GET_ProjectSummaryTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectSummary";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectSummaryData")
    public Iterator<Object[]> getProjectSummaryData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "getProjectSummaryData", dependsOnMethods = "api.tests.POST_ProjectTest.createProject")
    public void getProjectSummary(Map<String, String> data) {
        String label = CommonHelper.get(data, "scenario");
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        String overrideId = CommonHelper.get(data, "projectId");
        String dynamicProjectId = POST_ProjectTest.latestProjectId;

        int projectId;

        if (!overrideId.isEmpty()) {
            try {
                projectId = Integer.parseInt(overrideId.trim());
                ExtentReportManager.logInfoDetails("Using override projectId: " + overrideId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid override projectId format: " + overrideId);
                Assert.fail("Invalid override projectId format from Excel: " + overrideId);
                return;
            }
        } else if (dynamicProjectId != null && !dynamicProjectId.trim().isEmpty()) {
            try {
                projectId = Integer.parseInt(dynamicProjectId.trim());
                ExtentReportManager.logInfoDetails("Using dynamic projectId from POST: " + dynamicProjectId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid dynamic projectId format from POST: " + dynamicProjectId);
                Assert.fail("Invalid dynamic projectId format from POST response: " + dynamicProjectId);
                return;
            }
        } else {
            ExtentReportManager.logFailureDetails("No valid projectId found to test.");
            Assert.fail("No projectId available for testing.");
            return;
        }

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        Response resp = ProjectEndPoints.getProjectSummary(projectId, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (expectedStatus == 200) {
                // Validate important fields from summary response using correct JsonPath keys
            	CommonHelper.assertField(resp, "result['Irth Project ID']", String.valueOf(projectId));
            	CommonHelper.assertField(resp, "result['Project Name']", data.get("projectName"));
            	CommonHelper.assertField(resp, "result['Project Type']", data.get("projectType"));
            	CommonHelper.assertField(resp, "result['Project Status']", data.get("projectStatus"));
            	CommonHelper.assertField(resp, "result['Area']", data.get("projectArea"));
            	CommonHelper.assertField(resp, "result['Abbreviation']", data.get("Abbreviation"));
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }

   
}
