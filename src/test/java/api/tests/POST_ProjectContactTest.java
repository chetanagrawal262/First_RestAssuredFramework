

package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectContact;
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

import static api.utilities.CommonHelper.*;

@Listeners(Setup.class)
public class POST_ProjectContactTest extends BaseTest {

    private static final String SHEET_NAME = "PostProjectContact";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestProjectContactId;
    public static String latestProjectId;

    @DataProvider(name = "ProjectContact")
    public Iterator<Object[]> ProjectContact() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            if (isBlankProjectContactRow(row)) continue;
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "ProjectContact")
    public void createProjectContact(Map<String, String> data) {
        String label = scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Build payload from Excel
        ProjectContact contact = buildProjectContactPayload(data);

        int expectedStatus = parseIntSafe(get(data, "expectedStatusCode"), 200);
        String expectedMessage = get(data, "expectedMessage");
        String assertId = get(data, "assertId");

        ExtentReportManager.logInfoDetails("Expected Status: " + expectedStatus + ", Message: '" + expectedMessage + "'");

        // Use projectId from previously created project
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        // API call
        Response resp = ProjectEndPoints.PostProjectContact(projectId, contact, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (!expectedMessage.isEmpty()) {
                handleResponseValidation(resp, expectedStatus, expectedMessage);
            }

            if (expectedStatus < 400 && "Y".equalsIgnoreCase(assertId)) {
                String uid = safeJsonString(resp, "result.irthUniqueId");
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
   
    // Payload Builder
    
    private ProjectContact buildProjectContactPayload(Map<String, String> data) {
        ProjectContact c = new ProjectContact();

      
        
        c.setEntityID(CommonHelper.RandomId(data.get("entityID")));
        c.setExtEntityID(CommonHelper.RandomExtId(data.get("extEntityID")));
        c.setProjectContactType(get(data, "projectContactType"));
        c.setFirstName(get(data, "firstName"));
        c.setMiddleName(get(data, "middleName"));
        c.setLastName(get(data, "lastName"));
        c.setTitle(get(data, "title"));
        c.setSuffix(get(data, "suffix"));
        c.setEntityName(get(data, "entityName"));
        c.setProjectEntityType(get(data, "projectEntityType"));
        c.setVendorNumber(get(data, "vendorNumber"));
        c.setProjectW9Flag(get(data, "projectW9Flag"));
        c.setProjectPaymentMethod(get(data, "projectPaymentMethod"));
        c.setPrimaryAddress(get(data, "primaryAddress"));
        c.setAddressId(parseIntSafe(get(data, "addressId"), 0));
        c.setAddressLine1(get(data, "addressLine1"));
        c.setAddressLine2(get(data, "addressLine2"));
        c.setAddressLine3(get(data, "addressLine3"));
        c.setPoBox(get(data, "poBox"));
        c.setCity(get(data, "city"));
        c.setState(get(data, "state"));
        c.setZipCode(get(data, "zipCode"));
        c.setZipCodeExtension(get(data, "zipCodeExtension"));
        c.setPreferredContact(get(data, "preferredContact"));
        c.setContactId(parseIntSafe(get(data, "contactId"), 0));
        c.setHomePhone(get(data, "homePhone"));
        c.setCellPhone(get(data, "cellPhone"));
        c.setWorkPhone(get(data, "workPhone"));
        c.setEmail(get(data, "email"));

        return c;
    }

    
    // Response Validation
  
    private void handleResponseValidation(Response resp, int expectedStatus, String expectedMessage) {
        String actualMessage = null;

        if (expectedStatus < 400) {
            //  Success
            actualMessage = safeJsonString(resp, "result.message");
            Assert.assertTrue(
                    actualMessage != null && actualMessage.contains(expectedMessage),
                    "Expected message to contain '" + expectedMessage + "' but was: '" + actualMessage + "'"
            );

            // Extract EntityID if present
            String entityID = extractContactId(actualMessage);
            if (entityID != null) {
                latestProjectContactId = entityID;
                ExtentReportManager.logPassDetails("Extracted and stored ProjectContactID: " + entityID);
            } else {
                ExtentReportManager.logInfoDetails("No ProjectContactID found in response message.");
            }

        } else {
            //  Error Case
            List<String> errors = null;
            try {
                errors = resp.jsonPath().getList("errors");
            } catch (Exception ignored) {}

            boolean found = errors != null && errors.stream().anyMatch(
                    e -> e != null && e.contains(expectedMessage));

            if (!found) {
                actualMessage = safeJsonString(resp, "error");
                if (actualMessage == null || actualMessage.trim().isEmpty()) {
                    actualMessage = safeJsonString(resp, "detail");
                }
                found = actualMessage != null && actualMessage.contains(expectedMessage);
            }

            Assert.assertTrue(found,
                    "Expected substring '" + expectedMessage + "' in error response but was: " + actualMessage);
        }

        ExtentReportManager.logPassDetails("Message validated successfully.");
    }

    // Extract numeric ID from success message
    private String extractContactId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectContactID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}