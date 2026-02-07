package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.Project;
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

@Listeners(Setup.class)
public class POST_ProjectTest extends BaseTest {

    private static final String SHEET_NAME = "CreateProject";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestProjectId;   //stores projectID for next tests

    @DataProvider(name = "createProjectData")
    public Iterator<Object[]> createProjectData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankAddProjectRow(row)) continue; // skip the blank rows
            out.add(new Object[]{row});
        }
        return out.iterator();   //TestNG runs test per row
    }

    @Test(dataProvider = "createProjectData")
    public void createProject(Map<String, String> data) {         //receives one row at a time
        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        Project p = new Project();    //create POJO
        p.setProjectId(CommonHelper.parseIntSafe(data.get("projectId"), 0));
        p.setExtProjectId(CommonHelper.parseIntSafe(data.get("extProjectId"), 0));

        // Make projectNum unique by appending timestamp
        String uniqueProjectNum = String.valueOf(System.currentTimeMillis());
        p.setProjectNum(uniqueProjectNum);
        ExtentReportManager.logInfoDetails("Generated numeric projectNum: " + uniqueProjectNum);

        p.setProjectName(data.get("projectName"));
        p.setProjectType(data.get("projectType"));
        p.setProjectAbbreviation(data.get("projectAbbreviation"));
        p.setProjectArea(data.get("projectArea"));
        p.setProjectSizeLow(data.get("projectSizeLow"));
        p.setProjectSizeHigh(data.get("projectSizeHigh"));
        p.setProjectSizeActual(data.get("projectSizeLowActual"));
        p.setProjectStatus(data.get("projectStatus"));
        p.setProjectOperatingCompany(data.get("projectOperatingCompany"));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");
        String assertId = CommonHelper.get(data, "assertId");

        ExtentReportManager.logInfoDetails("Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        
        //Send API request
        Response resp = ProjectEndPoints.createProject(p, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (!expectedMessage.isEmpty()) {
                String actual = null;

                if (expectedStatus < 400) {
                    // Success case
                    actual = CommonHelper.safeJsonString(resp, "result.message");
                    Assert.assertTrue(actual != null && actual.contains(expectedMessage),    //Verifies that actual is non-null and that it contains the expected substring from Excel
                            "Expected substring '" + expectedMessage + "' in response but was: " + actual);
                    ExtentReportManager.logPassDetails("Message validated: " + actual);

                } else {
                    // Failure cases
                    List<String> actualErrors = new ArrayList<>();

                    try {
                        actualErrors = resp.jsonPath().getList("errors", String.class);
                    } catch (Exception ignored) {}

                    if (actualErrors == null || actualErrors.isEmpty()) {
                        String err = CommonHelper.safeJsonString(resp, "error");
                        if (err != null) actualErrors.add(err);

                        String det = CommonHelper.safeJsonString(resp, "detail");
                        if (det != null) actualErrors.add(det);
                    }

                    // expected messages (can be multiple, separated by ";" in Excel)
                    String[] expectedParts = expectedMessage.split(";");
                    for (String exp : expectedParts) {
                        String trimmed = exp.trim();
                        boolean found = actualErrors.stream().anyMatch(a -> a.trim().equals(trimmed));
                        Assert.assertTrue(found,
                                "Expected exact error '" + trimmed + "' not found in actual errors: " + actualErrors);
                    }

                    ExtentReportManager.logPassDetails("All expected error messages validated: " + actualErrors);
                }
            }

            if (expectedStatus < 400 && assertId.equalsIgnoreCase("Y")) {
                String uid = CommonHelper.safeJsonString(resp, "result.irthUniqueId");
                Assert.assertTrue(uid != null && !uid.trim().isEmpty(), "Expected non-blank result.irthUniqueId.");
                latestProjectId = uid;
                ExtentReportManager.logPassDetails("irthUniqueId validated and stored: " + uid);
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
