package api.tests;

import java.util.List;

import org.testng.annotations.Test;

import api.fixtures.TestSetup;
import api.payload.Article;
import api.payload.ArticleRequest;
import io.restassured.response.Response;
import api.scripts.*;
import api.dataproviders.ArticleDataProviders;

public class TestArticle extends TestSetup {

    private String slugId;

    @Test
    public void createArticel() {

        Article article = new Article();
        article.setTitle("abctest10");
        article.setDescription("abctest1");
        article.setBody("abctest1");
        article.setTagList(List.of("abc"));

        ArticleRequest articleRequest = new ArticleRequest();
        articleRequest.setArticle(article);
        Response res = ArticleEndpoints.createArticle(spec, articleRequest);
        res.then()
                .statusCode(201)
                .log().all();

        slugId = res.jsonPath().getString("article.slug");
        System.out.println("slugId = " + slugId);
    }

    @Test(dependsOnMethods = "createArticel")
    public void getArticle() {
        Response res = ArticleEndpoints.getArticle(spec, slugId);
        res.then()
                .statusCode(200)
                .log().all();
    }

    @Test(dependsOnMethods = "getArticle")
    public void updateArticle() {

        Article article = new Article();
        article.setTitle("abctest11");
        article.setDescription("abctest2");
        article.setBody("abctest5");
        article.setTagList(List.of("abc1"));
        article.setSlug(slugId);

        ArticleRequest articleRequest = new ArticleRequest();
        articleRequest.setArticle(article);
        Response res = ArticleEndpoints.updateArticle(spec, articleRequest, slugId);
        res.then()
                .log().all()
                .statusCode(200);

        slugId = res.jsonPath().getString("article.slug");
        System.out.println("slugId = " + slugId);

        Response res2 = ArticleEndpoints.getArticle(spec, slugId);
        res2.then()
                .statusCode(200)
                .log().all();

    }

    @Test(dependsOnMethods = "updateArticle")
    public void deleteArticle() {
        Response res = ArticleEndpoints.deleteArticle(spec, slugId);
        res.then()
                .statusCode(204)
                .log().all();
    }

}
