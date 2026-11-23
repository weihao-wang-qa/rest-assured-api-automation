package api.scripts;

import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import api.endpoints.ApiRoutes;
import api.payload.requests.ArticleRequest;
import io.qameta.allure.Step;

public final class ArticleApiClient {

    private ArticleApiClient() {
    }

    @Step("Create article")
    public static Response createArticle(RequestSpecification requestSpec, ArticleRequest articleRequest) {
        Response response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(articleRequest)
                .when()
                .post(ApiRoutes.CREATE_ARTICLE);

        return response;
    }

    @Step("Get article by slug")
    public static Response getArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slug", slugId)
                .when()
                .get(ApiRoutes.GET_ARTICLE);
        return response;
    }

    @Step("Update article")
    public static Response updateArticle(RequestSpecification requestSpec, ArticleRequest articleRequest,
            String slugId) {
        Response response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .pathParam("slug", slugId)
                .body(articleRequest)
                .when()
                .put(ApiRoutes.UPDATE_ARTICLE);

        return response;
    }

    @Step("Delete article")
    public static Response deleteArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slug", slugId)
                .when()
                .delete(ApiRoutes.DELETE_ARTICLE);
        return response;
    }

}
