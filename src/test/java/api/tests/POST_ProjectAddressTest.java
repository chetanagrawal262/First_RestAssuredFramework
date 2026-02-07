package api.tests;

import api.endpoints.ProjectEndPoints;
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
public class POST_ProjectAddressTest extends BaseTest {

    private static final String SHEET_NAME = "PostProjectAddress";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "projectAddressData")
    public Iterator<Object[]> projectAddressData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            // Use CommonHelper’s reusable blank-row check
            if (CommonHelper.isBlankProjectAddressRow(row)) continue;
            out.add(new Object[]{row});
        }

        return out.iterator();
    }

    @Test(dataProvider = "projectAddressData")
    public void createProjectAddress(Map<String, String> data) {
        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Ensure projectId is available from previous test
        String projectId = POST_ProjectTest.latestProjectId;
        Assert.assertTrue(projectId != null && !projectId.isEmpty(),
                "ProjectId is null/empty. Please ensure POST_ProjectTest ran first.");

        // Build request body from Excel data
        Map<String, Object> address = new HashMap<>();
        address.put("addressId", CommonHelper.parseIntSafe(data.get("addressId")));
        address.put("addressLine1", CommonHelper.get(data, "addressLine1"));
        address.put("addressLine2", CommonHelper.get(data, "addressLine2"));
        address.put("addressLine3", CommonHelper.get(data, "addressLine3"));
        address.put("city", CommonHelper.get(data, "city"));
        address.put("state", CommonHelper.get(data, "state"));
        address.put("zipCode", CommonHelper.get(data, "zipCode"));
        address.put("poBox", CommonHelper.get(data, "poBox"));
        address.put("zipCode2", CommonHelper.get(data, "zipCode2"));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        //  API call
        Response resp = ProjectEndPoints.PostProjectAddress(projectId, address, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // Validate response message if expected message is defined
            if (!expectedMessage.isEmpty()) {
                if (expectedStatus < 400) {
                    //  Success case
                    String actual = CommonHelper.safeJsonString(resp, "result.message");
                    Assert.assertTrue(
                            actual != null && actual.contains(expectedMessage),
                            "Expected substring '" + expectedMessage + "' in response but was: " + actual);
                    ExtentReportManager.logPassDetails("Message validated: " + actual);

                } else {
                    //  Error case: Check errors array or fields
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

                    String[] expectedParts = expectedMessage.split(";");
                    for (String exp : expectedParts) {
                        String trimmed = exp.trim();
                        boolean found = actualErrors.stream().anyMatch(a -> a.trim().equals(trimmed));
                        Assert.assertTrue(
                                found,
                                "Expected exact error '" + trimmed + "' not found in actual errors: " + actualErrors);
                    }

                    ExtentReportManager.logPassDetails("All expected error messages validated: " + actualErrors);
                }
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
