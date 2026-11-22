package api.fixtures;

import org.testng.annotations.BeforeClass;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import api.payload.UserObject;
import api.scripts.UserLogin;
import api.utils.GetUser;
import org.testng.annotations.Parameters;

public class TestSetup {

    protected RequestSpecification spec;

    @Parameters("loginUser")
    @BeforeClass(alwaysRun = true)
    public void beforeClass(String userName) {
        UserObject user = GetUser.getUser(userName);
        String token = UserLogin.getToken(user);
        spec = buildSpec(token);
    }

    protected static RequestSpecification buildSpec(String token) {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Token " + token)
                .build();
    }

}
