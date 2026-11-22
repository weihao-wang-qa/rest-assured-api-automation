package api.scripts;

import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import api.endpoints.Routes;
import api.payload.UserObject;

public class UserLogin {
    public static Response userLoginIn(UserObject userObject) {

        Response response = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(userObject)
                .when()
                .post(Routes.login_url);

        return response;
    }

    public static String getToken(UserObject userObject) {

        Response response = userLoginIn(userObject);
        return response.jsonPath().getString("user.token");
    }
}
