package api.scripts;

import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import api.endpoints.ApiRoutes;
import api.payload.requests.ArticleRequest;

public class ArticleApiClient {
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

    public static Response getArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slug", slugId)
                .when()
                .get(ApiRoutes.GET_ARTICLE);
        return response;
    }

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

    public static Response deleteArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slug", slugId)
                .when()
                .delete(ApiRoutes.DELETE_ARTICLE);
        return response;
    }

}
