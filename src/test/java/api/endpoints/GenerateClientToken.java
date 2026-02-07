package api.endpoints;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;


 
public class GenerateClientToken {

    public static class TokenResponse {
        public final String accessToken;
        public final long expiresInSeconds;
        public TokenResponse(String token, long expiresIn) {
            this.accessToken = token;
            this.expiresInSeconds = expiresIn;
        }
    }

    public static TokenResponse generateToken(String baseUrl, String clientName, String username, String password) {
        // request body
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        // POST
        String url = baseUrl + "/" + clientName + "/generate-client-token?api-version=1.0";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .post(url);

        
        response.then().log().all();

        // For quoted token string: "xxxxx.yyyy.zzzz"
        String raw = response.asString();
        String token = raw == null ? "" : raw.trim();
        if (token.startsWith("\"") && token.endsWith("\"")) {
            token = token.substring(1, token.length() - 1);
        }

        // TTL: default 3600s; try to read expires_in if present.
        long ttl = 3600;
        try {
            Object expiresObj = response.jsonPath().get("expires_in");
            if (expiresObj != null) {
                ttl = Long.parseLong(String.valueOf(expiresObj));
            }
        } catch (Exception ignored) {}

        return new TokenResponse(token, ttl);
    }
}

