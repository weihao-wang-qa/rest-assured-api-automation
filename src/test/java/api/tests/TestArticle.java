package api.tests;

import static org.hamcrest.Matchers.equalTo;

import java.util.List;

import org.testng.annotations.Test;

import api.dataproviders.ArticleDataProviders;
import api.fixtures.TestSetup;
import api.payload.Article;
import api.payload.ArticleRequest;
import api.scripts.ArticleApiClient;
import io.restassured.response.Response;

public class TestArticle extends TestSetup {

    @Test(dataProvider = "createArticleData", dataProviderClass = ArticleDataProviders.class)
    public void shouldCreateReadUpdateAndDeleteArticle(Article article) {
        String articleSlug = null;

        try {
            ArticleRequest createRequest = new ArticleRequest();
            createRequest.setArticle(article);

            Response createResponse = ArticleApiClient.createArticle(spec, createRequest);
            createResponse.then()
                    .statusCode(201)
                    .body("article.title", equalTo(article.getTitle()))
                    .body("article.description", equalTo(article.getDescription()))
                    .body("article.body", equalTo(article.getBody()))
                    .body("article.tagList", equalTo(article.getTagList()));

            articleSlug = createResponse.jsonPath().getString("article.slug");

            ArticleApiClient.getArticle(spec, articleSlug)
                    .then()
                    .statusCode(200)
                    .body("article.slug", equalTo(articleSlug))
                    .body("article.title", equalTo(article.getTitle()));

            Article updatedArticle = new Article();
            updatedArticle.setTitle("Updated article");
            updatedArticle.setDescription("Updated description");
            updatedArticle.setBody("Updated body");
            updatedArticle.setTagList(List.of("Updated"));

            ArticleRequest updateRequest = new ArticleRequest();
            updateRequest.setArticle(updatedArticle);
            Response updateResponse = ArticleApiClient.updateArticle(spec, updateRequest, articleSlug);
            updateResponse.then()
                    .statusCode(200)
                    .body("article.title", equalTo(updatedArticle.getTitle()))
                    .body("article.description", equalTo(updatedArticle.getDescription()))
                    .body("article.body", equalTo(updatedArticle.getBody()))
                    .body("article.tagList", equalTo(updatedArticle.getTagList()));

            articleSlug = updateResponse.jsonPath().getString("article.slug");
            ArticleApiClient.getArticle(spec, articleSlug)
                    .then()
                    .statusCode(200)
                    .body("article.title", equalTo(updatedArticle.getTitle()));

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
}
