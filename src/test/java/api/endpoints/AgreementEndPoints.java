package api.endpoints;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;

public class AgreementEndPoints {

    public static Response PostCreateAgreement(int projectId, Object payload, String token, String baseUrl) {
        return given()
                .baseUri(baseUrl)
                .basePath("api/v1/agreements/{projectId}")
                .pathParam("projectId", projectId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(payload)
                .when()
                .post()
                .thenReturn();
      } 
	
	
	
	
}
