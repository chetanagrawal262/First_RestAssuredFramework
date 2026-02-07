package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectCreatePeriod;
import api.tests.BaseTest;
import api.utilities.ExcelUtils;
import api.utilities.CommonHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import reporting.ExtentReportManager;
import reporting.Setup;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Listeners(Setup.class)
public class POST_CreatePeriodTest extends BaseTest {

    private static final String SHEET_NAME = "PostCreatePeriod";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestPeriodId;
    public static String latestProjectId;

    @DataProvider(name = "CreatePeriod")
    public Iterator<Object[]> CreatePeriod() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankCreatePeriodRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "CreatePeriod")
    public void createPeriod(Map<String, String> data) {
        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload from Excel
        ProjectCreatePeriod p = new ProjectCreatePeriod();
        p.setPeriodTypeId(CommonHelper.parseIntSafe(data.get("periodTypeId")));
        p.setYear(CommonHelper.parseIntSafe(data.get("year")));
        p.setPeriodStartDate(data.get("periodStartDate"));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");
        String assertId = CommonHelper.get(data, "assertId");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Use latest projectId from previous POST Create Project
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = ProjectEndPoints.PostCreatePeriod(projectId, p, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            // Validate status code
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // Validate message (if present)
            if (!expectedMessage.isEmpty()) {
                String actualMessage = null;

                if (expectedStatus < 400) {
                    // Success response
                    actualMessage = CommonHelper.safeJsonString(resp, "result.message");

                    Assert.assertTrue(
                            actualMessage != null && actualMessage.contains(expectedMessage),
                            "Expected message to contain '" + expectedMessage + "' but was: '" + actualMessage + "'"
                    );

                    // Extract PeriodID from message
                    String periodId = extractPeriodId(actualMessage);
                    if (periodId != null) {
                        latestPeriodId = periodId;
                        ExtentReportManager.logPassDetails("Extracted and stored PeriodID: " + periodId);
                    } else {
                        ExtentReportManager.logInfoDetails("No PeriodID found in response message.");
                    }

                } else {
                    // Failure case
                    boolean found = false;

                    List<String> errors = resp.jsonPath().getList("errors");
                    if (errors != null) {
                        found = errors.stream().anyMatch(
                                e -> e != null && e.contains(expectedMessage)
                        );
                    }

                    if (!found) {
                        actualMessage = CommonHelper.safeJsonString(resp, "error");
                        if (actualMessage == null || actualMessage.trim().isEmpty()) {
                            actualMessage = CommonHelper.safeJsonString(resp, "detail");
                        }
                        found = actualMessage != null && actualMessage.contains(expectedMessage);
                    }

                    Assert.assertTrue(found,
                            "Expected substring '" + expectedMessage + "' in error response but was: " + actualMessage);
                }

                ExtentReportManager.logPassDetails("Message validated successfully.");
            }

            // Validate irthUniqueId if required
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

    // Extract PeriodID from message
    private String extractPeriodId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("PeriodID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}
