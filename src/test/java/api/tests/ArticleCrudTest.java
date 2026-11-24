package api.tests;

import org.testng.annotations.Test;

import api.dataproviders.ArticleDataProviders;
import api.fixtures.TestSetup;
import api.payload.requests.Article;
import api.payload.requests.ArticleRequest;
import api.scripts.ArticleApiClient;
import api.utils.AssertUtils;
import io.restassured.response.Response;
import api.testdata.ArticleCrudData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

@Epic("Conduit API")
@Feature("Article Management")
@Story("Article CRUD")
public class ArticleCrudTest extends TestSetup {

        @Test(dataProvider = "createArticleData", dataProviderClass = ArticleDataProviders.class)
        public void shouldCreateReadUpdateAndDeleteArticle(ArticleCrudData articleCrudData) {
                String articleSlug = null;

                try {
                        // Create article
                        Article article = articleCrudData.getCreateArticle();
                        ArticleRequest createRequest = new ArticleRequest();
                        createRequest.setArticle(article);
                        Response createResponse = ArticleApiClient.createArticle(requestSpec, createRequest);
                        AssertUtils.assertArticleResponse(201, createResponse, article, userName);
                        createResponse.then().spec(responseSpec);
                        articleSlug = createResponse.jsonPath().getString("article.slug");

                        // Get article after creating
                        Response getResponseAfterCreating = ArticleApiClient.getArticle(requestSpec, articleSlug);
                        getResponseAfterCreating.then().spec(responseSpec);
                        AssertUtils.assertArticleResponse(200, getResponseAfterCreating, article, userName);

                        // Update article
                        Article updatedArticle = articleCrudData.getUpdateArticle();
                        ArticleRequest updateRequest = new ArticleRequest();
                        updateRequest.setArticle(updatedArticle);
                        Response updateResponse = ArticleApiClient.updateArticle(requestSpec, updateRequest, articleSlug);
                        AssertUtils.assertArticleResponse(200, updateResponse, updatedArticle, userName);
                        updateResponse.then().spec(responseSpec);
                        articleSlug = updateResponse.jsonPath().getString("article.slug");

                        // Get article after updating
                        Response getResponseAfterUpdating = ArticleApiClient.getArticle(requestSpec, articleSlug);
                        AssertUtils.assertArticleResponse(200, getResponseAfterUpdating, updatedArticle, userName);
                        getResponseAfterUpdating.then().spec(responseSpec);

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
