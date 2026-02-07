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
public class GET_ProjectIdByNumberNameTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectIdByNumberName"; 
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectIdData")
    public Iterator<Object[]> getProjectIdData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "getProjectIdData")
    public void getProjectIdByNumberAndName(Map<String, String> data) {
        String scenario = CommonHelper.get(data, "scenario");
        ExtentReportManager.logInfoDetails("Scenario: " + scenario);

        String projectNumber = CommonHelper.get(data, "projectNumber");
        String projectName = CommonHelper.get(data, "projectName");
        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedProjectId = CommonHelper.get(data, "expectedProjectId");

        Response resp = ProjectEndPoints.getProjectIdByNumberAndName(projectNumber, projectName, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (expectedStatus == 200) {
                String actualProjectId = CommonHelper.safeJsonString(resp, "result.project");

                if (!expectedProjectId.isEmpty()) {
                    Assert.assertEquals(actualProjectId, expectedProjectId,
                            "Mismatch in projectId for ProjectNumber=" + projectNumber + ", ProjectName=" + projectName);
                    ExtentReportManager.logPassDetails("Validated projectId: " + actualProjectId);
                } else {
                    Assert.assertNotNull(actualProjectId, "ProjectId should not be null");
                    ExtentReportManager.logPassDetails("Fetched dynamic projectId: " + actualProjectId);
                }
            }
        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }

    
}