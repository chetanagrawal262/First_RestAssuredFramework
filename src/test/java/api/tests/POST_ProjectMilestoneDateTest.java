package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectMilestoneDate;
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
public class POST_ProjectMilestoneDateTest extends BaseTest {

    private static final String SHEET_NAME = "PostProjectMilestoneDate";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestProjectMilestoneId;
    public static String latestProjectId;

    @DataProvider(name = "ProjectMilestoneDate")
    public Iterator<Object[]> ProjectMilestoneDate() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankProjectMilestoneRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "ProjectMilestoneDate")
    public void createProjectMilestoneDate(Map<String, String> data) {
        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload from Excel
        ProjectMilestoneDate p = new ProjectMilestoneDate();
        p.setMilestoneID(CommonHelper.parseIntSafe(data.get("milestoneID")));
        p.setExtMilestoneID(data.get("extMilestoneID"));
        p.setMilestoneDateName(data.get("milestoneDateName"));
        p.setMilestoneExpectedStartDate(data.get("milestoneExpectedStartDate"));
        p.setMilestoneExpectedEndDate(data.get("milestoneExpectedEndDate"));
        p.setMilestoneActualStartDate(data.get("milestoneActualStartDate"));
        p.setMilestoneActualEndDate(data.get("milestoneActualEndDate"));
        p.setMilestonePercentComplete(CommonHelper.parseIntSafe(data.get("milestonePercentComplete")));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");
        String assertId = CommonHelper.get(data, "assertId");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Use projectId from previously created project
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);
        Response resp = ProjectEndPoints.PostProjectMilestoneDate(projectId, p, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            // Validate status code
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // Validate message and extract ProjectMilestoneID
            if (!expectedMessage.isEmpty()) {
                String actualMessage = null;

                if (expectedStatus < 400) {
                    actualMessage = CommonHelper.safeJsonString(resp, "result.message");
                    Assert.assertTrue(
                            actualMessage != null && actualMessage.contains(expectedMessage),
                            "Expected message to contain '" + expectedMessage + "' but was: '" + actualMessage + "'"
                    );

                    // Extract milestone ID
                    String milestoneId = extractMilestoneId(actualMessage);
                    if (milestoneId != null) {
                        latestProjectMilestoneId = milestoneId;
                        ExtentReportManager.logPassDetails("Extracted and stored ProjectMilestoneID: " + milestoneId);
                    } else {
                        ExtentReportManager.logInfoDetails("No ProjectMilestoneID found in response message.");
                    }

                } else {
                    List<String> errors = resp.jsonPath().getList("errors");
                    boolean found = errors != null && errors.stream().anyMatch(
                            e -> e != null && e.contains(expectedMessage));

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

            // Validate and store unique ID (irthUniqueId)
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

    // Extract ProjectMilestoneID from success message
    private String extractMilestoneId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectMilestoneID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}
