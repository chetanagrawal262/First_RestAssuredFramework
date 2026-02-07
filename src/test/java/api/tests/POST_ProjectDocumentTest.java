package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectDocument;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Listeners(Setup.class)
public class POST_ProjectDocumentTest extends BaseTest {

    private static final String SHEET_NAME = "PostProjectDocument";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestDocumentID;
    public static String latestProjectId;
  

    @DataProvider(name = "CreateDocument")
    public Iterator<Object[]> CreateDocument() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankCreateDocumentRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "CreateDocument")
    public void CreateProjectDocument(Map<String, String> data) {

        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload
        ProjectDocument p = new ProjectDocument();

        p.setProjectDocumentID(CommonHelper.RandomId(data.get("projectDocumentID")));
        p.setExtProjectDocumentID(CommonHelper.RandomExtId(data.get("extProjectDocumentID")));
        p.setDocumentCategory(data.get("documentCategory"));
        p.setDocumentDescription(data.get("documentDescription"));
        p.setDocumentName(data.get("documentName"));
        p.setDocumentContent(data.get("documentContent"));
        p.setDocumentDraftFinal(data.get("documentDraftFinal"));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Get projectId from CreateProject test
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = ProjectEndPoints.PostProjectDocument(projectId, p, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            // Validate expected message if supplied
            if (!expectedMessage.isEmpty()) {

                String actualMessage = null;

                if (expectedStatus < 400) {
                    // SUCCESS
                    actualMessage = CommonHelper.safeJsonString(resp, "result.message");
                    Assert.assertTrue(actualMessage != null && actualMessage.contains(expectedMessage),
                            "Expected message to contain '" + expectedMessage + "' but was: '" + actualMessage + "'");

                    // Extract & store DocumentID similar to milestone extraction
                    String documentId = extractDocumentId(actualMessage);
                    if (documentId != null) {
                        latestDocumentID = documentId;
                        ExtentReportManager.logPassDetails("Extracted & Stored ProjectDocumentID: " + documentId);
                    } else {
                        ExtentReportManager.logInfoDetails("No ProjectDocumentID found in success message.");
                    }

                } else {
                    // FAILURE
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
    private String extractDocumentId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectDocumentID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}