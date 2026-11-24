package api.tests;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;
import static org.testng.Assert.assertNotNull;

import java.io.InputStream;

import org.testng.annotations.Test;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;

/**
 * Small standalone Rest Assured exercises for request parameters and file upload.
 *
 * These cases intentionally use fixed values and a public echo service. They demonstrate syntax
 * only; they are not data-driven tests of the Conduit API.
 */
public class HttpRequestParametersPracticeTest {
    private static final String HTTP_BIN_BASE_URI = "https://httpbin.org";
    private static final String UPLOAD_RESOURCE = "practice/upload-sample.txt";
    private static final String UPLOAD_CONTENT = "REST Assured multipart upload practice.";

    @Test(groups = "practice")
    public void shouldSendQueryParameters() {
        sendQueryParametersRequest();
    }

    @Step("Send GET request with query parameters")
    private void sendQueryParametersRequest() {
        RestAssured.given()
                .baseUri(HTTP_BIN_BASE_URI)
                .queryParam("topic", "rest-assured")
                .queryParam("level", "practice")
                .when()
                .get("/get")
                .then()
                .statusCode(200)
                .body("args.topic", equalTo("rest-assured"))
                .body("args.level", equalTo("practice"));
    }

    @Test(groups = "practice")
    public void shouldSendUrlEncodedFormParameters() {
        sendUrlEncodedFormParametersRequest();
    }

    @Step("Send POST request with URL-encoded form parameters")
    private void sendUrlEncodedFormParametersRequest() {
        RestAssured.given()
                .baseUri(HTTP_BIN_BASE_URI)
                .contentType(ContentType.URLENC)
                .formParam("userName", "practice-user")
                .formParam("purpose", "form-param")
                .when()
                .post("/post")
                .then()
                .statusCode(200)
                .body("form.userName", equalTo("practice-user"))
                .body("form.purpose", equalTo("form-param"));
    }

    @Test(groups = "practice")
    public void shouldUploadMultipartFile() throws Exception {
        try (InputStream uploadFile = getClass().getClassLoader().getResourceAsStream(UPLOAD_RESOURCE)) {
            assertNotNull(uploadFile, "Practice upload resource must be available on the classpath");
            uploadMultipartFileRequest(uploadFile);
        }
    }

    @Step("Send POST request with a multipart file")
    private void uploadMultipartFileRequest(InputStream uploadFile) {
        RestAssured.given()
                .baseUri(HTTP_BIN_BASE_URI)
                .multiPart("file", "upload-sample.txt", uploadFile, "text/plain")
                .when()
                .post("/post")
                .then()
                .statusCode(200)
                .body("files.file", startsWith(UPLOAD_CONTENT));
    }
}
