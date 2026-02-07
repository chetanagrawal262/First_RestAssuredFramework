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
public class GET_ProjectAddressTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectAddress";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectAddress")
    public Iterator<Object[]> getProjectDetailsData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "getProjectAddress", dependsOnMethods = "api.tests.POST_ProjectTest.createProject")
    public void getProjectAddress(Map<String, String> data) {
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

        int expectedStatus = CommonHelper.parseIntSafe(CommonHelper.get(data, "expectedStatusCode"), 200);
        Response resp = ProjectEndPoints.GetProjectAddress(projectId, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (expectedStatus == 200) {
             //   assertField(resp, "result.projectId", String.valueOf(projectId));
            	CommonHelper.assertField(resp, "result.addressLine1", data.get("addressLine1"));
            	CommonHelper.assertField(resp, "result.addressLine2", data.get("addressLine2"));
            	CommonHelper.assertField(resp, "result.addressLine3", data.get("addressLine3"));
            	CommonHelper.assertField(resp, "result.city", data.get("city"));
            	CommonHelper.assertField(resp, "result.state", data.get("state"));
            	CommonHelper.assertField(resp, "result.zipCode", data.get("zipCode"));
            	CommonHelper.assertField(resp, "result.poBox", data.get("poBox"));
            	CommonHelper.assertField(resp, "result.zipCode2", data.get("zipCode2"));
                
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }

   
}
