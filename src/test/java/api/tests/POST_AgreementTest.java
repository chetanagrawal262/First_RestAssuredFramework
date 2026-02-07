package api.tests;

import api.endpoints.AgreementEndPoints;
import api.payload.Agreement;
import api.payload.AgreementCustom;
import api.payload.AgreementCustomFields;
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
public class POST_AgreementTest extends BaseTest {

    private static final String SHEET_NAME = "CreateAgreement";
    private static final String FILE_PATH =
            "src/test/resources/testdata/AgreementModule.xlsx";

    public static String latestAgreementId;

    @DataProvider(name = "CreateAgreementData")
    public Iterator<Object[]> createAgreementData() {

        List<Map<String, String>> rows =
                ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);

        List<Object[]> out = new ArrayList<>();
        for (Map<String, String> row : rows) {
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "CreateAgreementData")
    public void createAgreement(Map<String, String> data) {

        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        Agreement payload = new Agreement();

        // Make agreement number UNIQUE
        String uniqueAgreementNumber =
                data.get("agreementNumber") + "_" + System.currentTimeMillis();

        payload.setAgreementNumber(uniqueAgreementNumber);
        payload.setAgreementName(data.get("agreementName"));
        payload.setAgreementType(data.get("agreementType"));
        payload.setAgreementStatus(data.get("agreementStatus"));
        payload.setAgreementLegalDesc(data.get("agreementLegalDesc"));

        // -------- Custom Fields --------
        List<AgreementCustomFields> fields =
                CommonHelper.buildCustomFields(data);

        if (!fields.isEmpty()) {
            AgreementCustom custom = new AgreementCustom();
            custom.setFields(fields);
            payload.setCustomField(custom);
        }

        int expectedStatus =
                CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);

        String expectedMessage =
                CommonHelper.get(data, "expectedMessage");

        int projectId =
                Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = AgreementEndPoints.PostCreateAgreement(
                projectId, payload, token, baseUrl);

        ExtentReportManager.logJson(resp.asPrettyString());

        resp.then().statusCode(expectedStatus);

        if (!expectedMessage.isEmpty()) {
            String actualMessage =
                    CommonHelper.safeJsonString(resp, "result.message");

            Assert.assertTrue(
                    actualMessage != null &&
                            actualMessage.contains(expectedMessage),
                    "Expected message not found"
            );
        }

        String agreementId =
                CommonHelper.safeJsonString(resp, "result.agreementID");

        if (agreementId != null && !agreementId.isEmpty()) {
            latestAgreementId = agreementId;
            ExtentReportManager.logPassDetails(
                    "Stored AgreementID: " + agreementId);
        }
    }

}
