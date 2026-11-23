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
import api.payload.requests.ArticleCrudData;
import api.payload.responses.ArticleResponse;
import api.payload.responses.ArticleResponseBody;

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
                        commonAssert(201, createResponse, article);
                        articleSlug = createResponse.jsonPath().getString("article.slug");

                        // Get article after creating
                        Response getResponseAfterCreating = ArticleApiClient.getArticle(spec, articleSlug);
                        commonAssert(200, getResponseAfterCreating, article);

                        // Update article
                        Article updatedArticle = articleCrudData.getUpdateArticle();
                        ArticleRequest updateRequest = new ArticleRequest();
                        updateRequest.setArticle(updatedArticle);
                        Response updateResponse = ArticleApiClient.updateArticle(spec, updateRequest, articleSlug);
                        commonAssert(200, updateResponse, updatedArticle);
                        articleSlug = updateResponse.jsonPath().getString("article.slug");

                        // Get article after updating
                        Response getResponseAfterUpdating = ArticleApiClient.getArticle(spec, articleSlug);
                        commonAssert(200, getResponseAfterUpdating, updatedArticle);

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

        protected void commonAssert(int statusCode, Response response, Article article) {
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

                assertFalse(articleResponseBody.getFavorited());
                assertEquals(articleResponseBody.getFavoritesCount(), 0);

                assertEquals(articleResponseBody.getAuthor().getUsername(), "user131131");
                assertEquals(articleResponseBody.getAuthor().getImage(),
                                "https://conduit-api.bondaracademy.com/images/smiley-cyrus.jpeg");
                assertEquals(articleResponseBody.getAuthor().isFollowing(), false);

        }

}
