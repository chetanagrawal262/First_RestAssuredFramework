package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectProductionData;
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
public class POST_ProductionDataTest extends BaseTest {

    private static final String SHEET_NAME = "PostProductionData";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

  

    @DataProvider(name = "ProductionData")
    public Iterator<Object[]> ProductionData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankProductionDataRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "ProductionData")
    public void ProductionData(Map<String, String> data) {

        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload
        ProjectProductionData p = new ProjectProductionData();

        

        p.setDateMonthYear(data.get("dateMonthYear"));
        p.setTurbineName(data.get("turbineName"));

        p.setProduction(CommonHelper.parseDoubleSafe(data.get("production")));  
        p.setDataOverride(CommonHelper.parseDoubleSafe(data.get("dataOverride")));
       

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Get projectId from CreateProject test
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = ProjectEndPoints.createProductionData(projectId, p, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            // Validate status code
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // Validate expected message if supplied
            if (!expectedMessage.isEmpty()) {
                String actualMessage = null;

                if (expectedStatus < 400) {
                    // SUCCESS
                    actualMessage = CommonHelper.safeJsonString(resp, "result.message");

                    Assert.assertTrue(
                            actualMessage != null && actualMessage.contains(expectedMessage),
                            "Expected message to contain '" + expectedMessage + "' but was: '" + actualMessage + "'"
                    );

                    ExtentReportManager.logPassDetails("Message validated: " + actualMessage);

                } else {
                    // FAILURE LOGIC
                    boolean found = CommonHelper.containsErrorMessage(resp, expectedMessage);

                    Assert.assertTrue(found,
                            "Expected substring '" + expectedMessage + "' in error response but message not found.");
                }

                ExtentReportManager.logPassDetails("Message validated successfully.");
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
