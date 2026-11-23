package api.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import org.testng.annotations.Test;

import api.dataproviders.ArticleDataProviders;
import api.fixtures.TestSetup;
import api.payload.requests.Article;
import api.payload.requests.ArticleRequest;
import api.scripts.ArticleApiClient;
import io.restassured.response.Response;
import api.testdata.ArticleCrudData;
import api.payload.responses.ArticleResponse;
import api.payload.responses.ArticleResponseBody;
import org.testng.annotations.Parameters;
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
                        Response createResponse = ArticleApiClient.createArticle(spec, createRequest);
                        assertArticleResponse(201, createResponse, article, userName);
                        articleSlug = createResponse.jsonPath().getString("article.slug");

                        // Get article after creating
                        Response getResponseAfterCreating = ArticleApiClient.getArticle(spec, articleSlug);
                        assertArticleResponse(200, getResponseAfterCreating, article, userName);

                        // Update article
                        Article updatedArticle = articleCrudData.getUpdateArticle();
                        ArticleRequest updateRequest = new ArticleRequest();
                        updateRequest.setArticle(updatedArticle);
                        Response updateResponse = ArticleApiClient.updateArticle(spec, updateRequest, articleSlug);
                        assertArticleResponse(200, updateResponse, updatedArticle, userName);
                        articleSlug = updateResponse.jsonPath().getString("article.slug");

                        // Get article after updating
                        Response getResponseAfterUpdating = ArticleApiClient.getArticle(spec, articleSlug);
                        assertArticleResponse(200, getResponseAfterUpdating, updatedArticle, userName);

                        ArticleApiClient.deleteArticle(spec, articleSlug)
                                        .then()
                                        .statusCode(204);

                        ArticleApiClient.getArticle(spec, articleSlug)
                                        .then()
                                        .statusCode(404);
                        articleSlug = null;
                } finally {
                        if (articleSlug != null) {
                                ArticleApiClient.deleteArticle(spec, articleSlug);
                        }
                }
        }

        private void assertArticleResponse(int statusCode, Response response, Article article, String userName) {
                response.then().statusCode(statusCode);
                ArticleResponse articleResponse = response.as(ArticleResponse.class);
                ArticleResponseBody articleResponseBody = articleResponse.getArticle();
                assertNotNull(articleResponseBody, "Response article must not be null");
                assertNotNull(articleResponseBody.getSlug(), "Article slug must not be null");
                assertNotNull(articleResponseBody.getCreatedAt(), "createdAt must not be null");
                assertNotNull(articleResponseBody.getUpdatedAt(), "updatedAt must not be null");
                assertNotNull(articleResponseBody.getAuthor(), "Author must not be null");

                assertEquals(articleResponseBody.getTitle(), article.getTitle());
                assertEquals(articleResponseBody.getDescription(), article.getDescription());
                assertEquals(articleResponseBody.getBody(), article.getBody());
                assertEquals(articleResponseBody.getTagList(), article.getTagList());

                assertNotNull(articleResponseBody.getFavorited());
                assertFalse(articleResponseBody.getFavorited());
                assertEquals(articleResponseBody.getFavoritesCount(), Integer.valueOf(0));

                assertEquals(articleResponseBody.getAuthor().getUsername(), userName);
                assertNotNull(articleResponseBody.getAuthor().getFollowing());
                assertFalse(articleResponseBody.getAuthor().getFollowing());

        }

}
