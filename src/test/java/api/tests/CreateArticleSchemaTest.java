package api.tests;

import org.testng.annotations.Test;

import api.dataproviders.ArticleDataProviders;
import api.fixtures.TestSetup;
import api.payload.requests.Article;
import api.payload.requests.ArticleRequest;
import api.scripts.ArticleApiClient;
import api.testdata.ArticleCrudData;
import api.utils.AssertUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@Epic("Conduit API")
@Feature("Article Management")
@Story("Article CRUD")
public class CreateArticleSchemaTest extends TestSetup {

    @Test(dataProvider = "createArticleData", dataProviderClass = ArticleDataProviders.class)
    public void createArticleSchemaTest(ArticleCrudData articleCrudData) {
        String articleSlug = null;
        try {
            // Create article
            Article article = articleCrudData.getCreateArticle();
            ArticleRequest createRequest = new ArticleRequest();
            createRequest.setArticle(article);
            Response createResponse = ArticleApiClient.createArticle(requestSpec, createRequest);
            createResponse.then()
                    .spec(responseSpec)
                    .body(matchesJsonSchemaInClasspath(
                            "schemas/articles/create-article-response.schema.json"));
            AssertUtils.assertArticleResponse(201, createResponse, article, userName);

            articleSlug = createResponse.then().extract().path("article.slug");

            // Get article after creating
            Response getResponseAfterCreating = ArticleApiClient.getArticle(requestSpec, articleSlug);
            getResponseAfterCreating.then()
                    .spec(responseSpec)
                    .body(matchesJsonSchemaInClasspath(
                            "schemas/articles/create-article-response.schema.json"));
            AssertUtils.assertArticleResponse(200, getResponseAfterCreating, article, userName);

            // Update article
            ArticleApiClient.deleteArticle(requestSpec, articleSlug)
                    .then()
                    .statusCode(204);

            ArticleApiClient.getArticle(requestSpec, articleSlug)
                    .then()
                    .statusCode(404);
            articleSlug = null;
        } finally {
            if (articleSlug != null) {
                ArticleApiClient.deleteArticle(requestSpec, articleSlug);
            }
        }
    }

}
