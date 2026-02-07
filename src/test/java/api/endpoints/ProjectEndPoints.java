package api.endpoints;

import api.payload.Project;
import io.restassured.response.Response;
import java.util.Map;
import static io.restassured.RestAssured.given;

public class ProjectEndPoints {

    public static Response createProject(Project project, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/project")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(project)
                .when()
                .post()
                .thenReturn();
    }

    public static Response getProjectDetails(int projectId, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/project-details")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .queryParam("projectId", projectId)
                .when()
                .get()
                .thenReturn();
    }
    
    public static Response ProjectStateCounty(int projectId, Object payload, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/{projectId}/state-county")
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post()
                .thenReturn();
    } 
    
    
    public static Response getProjectSummary(int projectId, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/project-summary")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .queryParam("projectId", projectId)
                .when()
                .get()
                .thenReturn();
    }
    
    public static Response getProjectIdByNumberAndName(String projectNumber, String projectName, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/by-projectName-and-projectNumber")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .queryParam("projectNumber", projectNumber)
                .queryParam("projectName", projectName)
                .when()
                .get()
                .thenReturn();
    }
    public static Response PostProjectAddress(String projectId, Map<String, Object> address, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/" + projectId + "/project-address")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(address)
                .when()
                .post()
                .thenReturn();
    }
    
    
    public static Response GetProjectAddress(int projectId, String token, String baseUrl) {
        return given()
        		  .baseUri(baseUrl)
                  .basePath("/api/v1/projects/by-project-id/project-address")
                  .header("Authorization", "Bearer " + token)
                  .header("Content-Type", "application/json")
                  .queryParam("projectId", projectId)
                  .when()
                  .get()
                  .thenReturn();
    }
    public static Response PostProjectMilestoneDate(int projectId, Object payload, String token, String baseUrl) {
    	 return given()
    	.baseUri(baseUrl)
         .basePath("/api/v1/projects/{projectId}/milestone-dates")
         .pathParam("projectId", projectId)
         .header("Authorization", "Bearer " + token)
         .header("Content-Type", "application/json")
         .body(payload)
         .when()
         .post()
         .thenReturn();
} 
    
    public static Response GetProjectMilestoneDate(int milestoneId, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .pathParam("milestoneId", milestoneId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get("/api/v1/projects/{milestoneId}/milestone-dates/by-milestoneId")
                .then()
                .extract()
                .response();
    }
    public static Response PostProjectContact(int projectId, Object payload, String token, String baseUrl) {
   	 return given()
   	.baseUri(baseUrl)
        .basePath("/api/v1/projects/{projectId}/project-contact")
        .pathParam("projectId", projectId)
        .header("Authorization", "Bearer " + token)
        .header("Content-Type", "application/json")
        .body(payload)
        .when()
        .post()
        .thenReturn();
} 
    public static Response PostCreatePeriod(int projectId, Object payload, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("/api/v1/projects/{projectId}/create-period")
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post()
                .thenReturn();
    }
    
 
   
   
    public static Response createRevenue(int projectId, Object payload, String token, String baseUrl) {
//        return given()
//                .baseUri(baseUrl)
//                .basePath("/api/v1/projects/{projectId}/create-revenue")
//                .pathParam("projectId", projectId)
//                .header("Authorization", "Bearer " + token)
//                .header("Content-Type", "application/json")
//                .body(payload)
//                .when()
//                .post()
//                .thenReturn();
        
        return given()
                .log().all()  
                .baseUri(baseUrl)
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post("/api/v1/projects/{projectId}/create-revenue")
                .then()
                .log().all()  
                .extract()
                .response();  
         }
    
    public static Response createProductionData(int projectId, Object payload, String token, String baseUrl) {
      return given()
              .baseUri(baseUrl)
              .basePath("api/v1/projects/{projectId}/production-data")
              .pathParam("projectId", projectId)
              .header("Authorization", "Bearer " + token)
              .header("Content-Type", "application/json")
              .body(payload)
              .when()
              .post()
              .thenReturn();
    }   
    
    public static Response PostProjectDocument(int projectId, Object payload, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("api/v1/projects/{projectId}/project-documents")
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post()
                .thenReturn();
      }   
      
    public static Response GetProjectDocument(int documentId, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .pathParam("documentId", documentId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get("api/v1/projects/{documentId}/project-documents")
                .then()
                .extract()
                .response();
    }
    
    public static Response PostProjectNote(int projectId, Object payload, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("api/v1/projects/{projectId}/project-notes")
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post()
                .thenReturn();
      }   
      
    public static Response GetProjectNote(int documentId, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .pathParam("documentId", documentId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get("api/v1/projects/{projectId}/project-notes")
                .then()
                .extract()
                .response();
    }
    
    public static Response GetProjectContact(int entityID, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .pathParam("entityID", entityID)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get("/api/v1/projects/{entityID}/project-contact")
                .then()
                .extract()
                .response();
    }
    
    
    
    
    
}