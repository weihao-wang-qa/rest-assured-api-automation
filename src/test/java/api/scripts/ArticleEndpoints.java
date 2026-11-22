package api.scripts;

import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import api.endpoints.Routes;
import api.payload.ArticleRequest;

public class ArticleEndpoints {
    public static Response createArticle(RequestSpecification requestSpec, ArticleRequest articleRequest) {
        Response response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(articleRequest)
                .when()
                .post(Routes.create_article_url);

        return response;
    }

    public static Response getArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slugId", slugId)
                .when()
                .get(Routes.get_article_url);
        return response;
    }

    public static Response updateArticle(RequestSpecification requestSpec, ArticleRequest articleRequest,
            String slugId) {
        Response response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .pathParam("slugId", slugId)
                .body(articleRequest)
                .when()
                .put(Routes.put_article_url);

        return response;
    }

    public static Response deleteArticle(RequestSpecification requestSpec, String slugId) {
        Response response = given()
                .spec(requestSpec)
                .pathParam("slugId", slugId)
                .when()
                .delete(Routes.delete_article_url);
        return response;
    }

}
