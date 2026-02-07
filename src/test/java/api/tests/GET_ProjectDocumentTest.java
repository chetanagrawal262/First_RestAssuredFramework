package api.tests;

import api.endpoints.ProjectEndPoints;
import api.tests.BaseTest;
import api.tests.POST_ProjectDocumentTest;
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
public class GET_ProjectDocumentTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectDocument";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectDocumentData")
    public Iterator<Object[]> getProjectDocumentData() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "getProjectDocumentData",
            dependsOnMethods = "api.tests.POST_ProjectDocumentTest.CreateProjectDocument")
    public void getProjectDocument(Map<String, String> data) {

        String label = CommonHelper.get(data, "scenario");
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        String overrideDocId = CommonHelper.get(data, "documentId");
        String dynamicDocId = POST_ProjectDocumentTest.latestDocumentID;

        int documentId;
        if (!overrideDocId.isEmpty()) {
            try {
                documentId = Integer.parseInt(overrideDocId.trim());
                ExtentReportManager.logInfoDetails("Using override projectDocumentID: " + overrideDocId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid override projectDocumentID: " + overrideDocId);
                Assert.fail("Invalid projectDocumentID format from Excel: " + overrideDocId);
                return;
            }
        } else if (dynamicDocId != null && !dynamicDocId.trim().isEmpty()) {
            try {
                documentId = Integer.parseInt(dynamicDocId.trim());
                ExtentReportManager.logInfoDetails("Using dynamic projectDocumentID from POST: " + dynamicDocId);
            } catch (NumberFormatException e) {
                ExtentReportManager.logFailureDetails("Invalid dynamic projectDocumentID format from POST: " + dynamicDocId);
                Assert.fail("Invalid projectDocumentID format from POST response: " + dynamicDocId);
                return;
            }
        } else {
            ExtentReportManager.logFailureDetails("No valid projectDocumentID found to test.");
            Assert.fail("No projectDocumentID available for testing.");
            return;
        }

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        Response resp = ProjectEndPoints.GetProjectDocument(documentId, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (expectedStatus == 200) {

             //   CommonHelper.assertField(resp, "result.projectDocumentID", String.valueOf(documentId));
             //   CommonHelper.assertField(resp, "result.extProjectDocumentID", data.get("extProjectDocumentID"));
                CommonHelper.assertField(resp, "result.docTitle", data.get("documentCategory"));
                CommonHelper.assertField(resp, "result.docDescription", data.get("documentDescription"));
                CommonHelper.assertField(resp, "result.docName", data.get("docName"));
                CommonHelper.assertField(resp, "result.documentCategoryId", data.get("documentCategoryId"));
                CommonHelper.assertField(resp, "result.draftFinal", data.get("draftFinal"));
                CommonHelper.assertField(resp, "result.createdById", data.get("createdById"));
                CommonHelper.assertField(resp, "result.lastUpdById", data.get("lastUpdById"));

                ExtentReportManager.logPassDetails("All document fields validated successfully.");

            } else if (!expectedMessage.isEmpty()) {

                String actualMessage = CommonHelper.safeJsonString(resp, "message");
                Assert.assertTrue(
                        actualMessage != null && actualMessage.contains(expectedMessage),
                        "Expected message to contain '" + expectedMessage + "' but got '" + actualMessage + "'"
                );
                ExtentReportManager.logPassDetails("Error message validated successfully.");
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
