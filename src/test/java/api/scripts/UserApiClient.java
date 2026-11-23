package api.scripts;

import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import api.endpoints.ApiRoutes;
import api.filters.AllureRequestResponseFilter;
import api.payload.requests.LoginRequest;
import static org.testng.Assert.assertNotNull;

public final class UserApiClient {
    private UserApiClient() {
        // Utility class.
    }

    public static Response login(LoginRequest loginRequest) {

        Response response = given()
                .baseUri(ApiRoutes.BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(new AllureRequestResponseFilter())
                .body(loginRequest)
                .when()
                .post(ApiRoutes.LOGIN);

        return response;
    }

    public static String loginAndGetToken(LoginRequest loginRequest) {

        Response response = login(loginRequest);
        response.then().statusCode(200);
        String token = response.jsonPath().getString("user.token");
        assertNotNull(token, "Login response token must not be null");
        return token;
    }
}
