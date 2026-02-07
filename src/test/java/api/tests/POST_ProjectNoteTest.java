package api.tests;

import api.endpoints.ProjectEndPoints;
import api.payload.ProjectNote;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.*;

@Listeners(Setup.class)
public class POST_ProjectNoteTest extends BaseTest {

    private static final String SHEET_NAME = "PostProjectNote";
    private static final String FILE_PATH = "src/test/resources/testdata/ProjectModule.xlsx";

    public static String latestNoteID;
    
    
    @DataProvider(name = "CreateNote")
    public Iterator<Object[]> CreateNote() {
        List<Map<String, String>> rows = ExcelUtils.getAllTestDataFromSheets(FILE_PATH, SHEET_NAME);
        List<Object[]> out = new ArrayList<>();

        for (Map<String, String> row : rows) {
            if (CommonHelper.isBlankCreateNoteRow(row)) continue;  
            out.add(new Object[]{row});
        }
        return out.iterator();
    }

    @Test(dataProvider = "CreateNote")
    public void CreateProjectNote(Map<String, String> data) {

        String label = CommonHelper.scenarioLabel(data);
        ExtentReportManager.logInfoDetails("Scenario: " + label);

        // Payload
        ProjectNote n = new ProjectNote();
        n.setProjectNoteID(CommonHelper.RandomId(data.get("projectNoteID")));
        n.setExtProjectNoteID(CommonHelper.RandomExtId(data.get("extProjectNoteID")));
        n.setNoteActivityDate(data.get("noteActivityDate"));
        n.setNoteAgent(data.get("noteAgent"));
        n.setNoteCategory(data.get("noteCategory"));
        n.setNotePriority(data.get("notePriority"));
        n.setNotesText(data.get("notesText"));

        int expectedStatus = CommonHelper.parseIntSafe(data.get("expectedStatusCode"), 200);
        String expectedMessage = CommonHelper.get(data, "expectedMessage");

        ExtentReportManager.logInfoDetails(
                "Expected Status: " + expectedStatus + ", Expected Message: " + expectedMessage);

        // fetch projectId created from POST Project test
        int projectId = Integer.parseInt(POST_ProjectTest.latestProjectId);

        Response resp = ProjectEndPoints.PostProjectNote(projectId, n, token, baseUrl);
        ExtentReportManager.logJson(resp.asPrettyString());

        try {
            resp.then().statusCode(expectedStatus);
            ExtentReportManager.logPassDetails("Status code validated: " + expectedStatus);

            if (!expectedMessage.isEmpty()) {

                String actualMessage = CommonHelper.safeJsonString(resp, "result.message");

                if (expectedStatus < 400) {
                    Assert.assertTrue(actualMessage != null && actualMessage.contains(expectedMessage),
                            "Expected message '" + expectedMessage + "' but found: " + actualMessage);

                    // Extract noteID from success message
                    String noteId = extractNoteId(actualMessage);
                    if (noteId != null) {
                        latestNoteID = noteId;
                        ExtentReportManager.logPassDetails("Extracted & Stored NoteID: " + latestNoteID);
                    }

                } else {
                    boolean found = CommonHelper.containsErrorMessage(resp, expectedMessage);
                    Assert.assertTrue(found,
                            "Expected substring '" + expectedMessage + "' not found in error response.");
                }
            }

        } catch (AssertionError e) {
            ExtentReportManager.logFailureDetails("Validation failed: " + e.getMessage());
            throw e;
        }
    }

    // Extract numeric NoteID from message
    private String extractNoteId(String message) {
        if (message == null) return null;
        Pattern pattern = Pattern.compile("ProjectNoteID\\s+(\\d+)");
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}

