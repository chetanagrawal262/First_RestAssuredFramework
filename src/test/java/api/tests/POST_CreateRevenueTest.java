package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectCreateRevenue;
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
public class POST_CreateRevenueTest extends BaseTest {

    private static final String SHEET_NAME = "PostCreateRevenue";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestRevenueId;

    @DataProvider(name = "CreateRevenue")
    public Iterator<Object[]> CreateRevenue() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankCreateRevenueRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "CreateRevenue")
    public void createRevenue(Map<String, String> data) {

        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload
        ProjectCreateRevenue p = new ProjectCreateRevenue();

        // revenueDataID (use 0 if blank)
        p.setRevenueDataID(CommonHelper.RandomId(data.get("revenueDataID")));

        // New logic for extRevenueDataID with NA support
        p.setExtRevenueDataID(
                CommonHelper.RandomExtId(data.get("extRevenueDataID"))
        );

        p.setDataMonthYear(data.get("dataMonthYear"));
        p.setTurbineClass(data.get("turbineClass"));

        p.setMermWh(CommonHelper.parseDoubleSafe(data.get("mermWh")));  
        p.setSalesRevenue(CommonHelper.parseDoubleSafe(data.get("salesRevenue")));
        p.setRecRevenue(CommonHelper.parseDoubleSafe(data.get("recRevenue")));
        p.setBilateralTradeRevenue(CommonHelper.parseDoubleSafe(data.get("bilateralTradeRevenue")));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Get projectId from CreateProject test
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = ProjectEndPoints.createRevenue(projectId, p, token, baseUrl);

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
