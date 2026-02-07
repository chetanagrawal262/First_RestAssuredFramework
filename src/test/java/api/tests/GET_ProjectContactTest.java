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
public class GET_ProjectContactTest extends BaseTest {

    private static final String SHEET_NAME = "GetProjectContact";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    @DataProvider(name = "getProjectContactData")
    public Iterator<Object[]> getProjectContactData() {
        List<Map<String, String>> rows =
                ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);

        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(
        dataProvider = "getProjectContactData",
        dependsOnMethods = "api.tests.POST_ProjectContactTest.createProjectContact"
    )
    public void getProjectContact(Map<String, String> data) {

        String label = CommonHelper.get(data, "scenario");
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        
        String overrideEntityId = CommonHelper.get(data, "entityId");
        String dynamicEntityId = POST_ProjectContactTest.latestProjectContactId;

        int entityId;

        if (!overrideEntityId.isEmpty()) {
            try {
                entityId = Integer.parseInt(overrideEntityId.trim());
                ExtentReportManager.logInfoDetails(
                        "Using override EntityID from Excel: " + entityId);
            } catch (NumberFormatException e) {
                Assert.fail("Invalid entityId in Excel: " + overrideEntityId);
                return;
            }
        } else if (dynamicEntityId != null && !dynamicEntityId.trim().isEmpty()) {
            try {
                entityId = Integer.parseInt(dynamicEntityId.trim());
                ExtentReportManager.logInfoDetails(
                        "Using EntityID from POST_ProjectContact: " + entityId);
            } catch (NumberFormatException e) {
                Assert.fail("Invalid EntityID from POST response: " + dynamicEntityId);
                return;
            }
        } else {
            Assert.fail("No EntityID available for GET Project Contact");
            return;
        }


        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

  
        Response resp =ProjectEndPoints.GetProjectContact(entityId, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails(
                    "Status code validated: " + expectedStatus);

            if (expectedStatus == 200) { 
            	
                CommonHelper.assertField(resp, "result.firstName", data.get("firstName"));
                CommonHelper.assertField(resp, "result.middleName", data.get("middleName"));
                CommonHelper.assertField(resp, "result.lastName", data.get("lastName"));
                CommonHelper.assertField(resp, "result.title", data.get("title"));
                CommonHelper.assertField(resp, "result.suffix", data.get("suffix"));
                CommonHelper.assertField(resp, "result.entityName", data.get("entityName"));
                CommonHelper.assertField(resp, "result.vendorNumber", data.get("vendorNumber"));

                CommonHelper.assertField(resp, "result.addressLine1", data.get("addressLine1"));
                CommonHelper.assertField(resp, "result.addressLine2", data.get("addressLine2"));
                CommonHelper.assertField(resp, "result.addressLine3", data.get("addressLine3"));
                CommonHelper.assertField(resp, "result.city", data.get("city"));
                CommonHelper.assertField(resp, "result.stateAbbreviation", data.get("stateAbbreviation"));
                CommonHelper.assertField(resp, "result.zipCode", data.get("zipCode"));
                CommonHelper.assertField(resp, "result.zipCodeExtension", data.get("zipCodeExtension"));

                CommonHelper.assertField(resp, "result.homePhone", data.get("homePhone"));
                CommonHelper.assertField(resp, "result.cellPhone", data.get("cellPhone"));
                CommonHelper.assertField(resp, "result.workPhone", data.get("workPhone"));
                CommonHelper.assertField(resp, "result.email", data.get("email"));
               

                ExtentReportManager.logPassDetails("All Project Contact fields validated successfully.");

            } else if (!expectedMessage.isEmpty()) {

                String actualMessage =CommonHelper.safeJsonString(resp, "message");

                Assert.assertTrue(
                        actualMessage != null && actualMessage.contains(expectedMessage), "Expected message '" + expectedMessage + "' but found '" + actualMessage + "'");

                ExtentReportManager.logPassDetails("Error message validated successfully.");
                      
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails(
                    "Validation failed: " + e.getMessage());
            throw e;
        }
    }
}
