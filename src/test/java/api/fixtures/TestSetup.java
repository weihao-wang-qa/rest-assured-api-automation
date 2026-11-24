package api.fixtures;

import org.testng.annotations.BeforeClass;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import api.endpoints.ApiRoutes;
import api.filters.AllureRequestResponseFilter;
import api.payload.requests.LoginRequest;
import api.scripts.UserApiClient;
import api.utils.TestUserProvider;

import org.testng.annotations.Parameters;

public class TestSetup {
    private static final int CONNECTION_TIMEOUT_MILLIS = 10_000;
    private static final int RESPONSE_TIMEOUT_MILLIS = 20_000;

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;
    protected String userName;

    @Parameters({ "loginUser", "userName" })
    @BeforeClass(alwaysRun = true)
    public void beforeClass(String loginUser, String userName) {
        this.userName = userName;
        LoginRequest user = TestUserProvider.getLoginRequest(loginUser);
        String token = UserApiClient.loginAndGetToken(user);
        requestSpec = buildRequestSpec(token);
        responseSpec = buildResponseSpec();
    }

    protected static RequestSpecification buildRequestSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(ApiRoutes.BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("Authorization", "Token " + token)
                .addFilter(new AllureRequestResponseFilter())
                .setConfig(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout", CONNECTION_TIMEOUT_MILLIS)
                                .setParam("http.socket.timeout", RESPONSE_TIMEOUT_MILLIS)
                                .setParam("http.conn-manager.timeout", (long) RESPONSE_TIMEOUT_MILLIS)))
                .build();
    }

    protected static ResponseSpecification buildResponseSpec() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();
    }

}
