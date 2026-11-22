package api.tests;

import java.util.List;

import org.testng.annotations.Test;

import api.fixtures.TestSetup;
import api.payload.Article;
import api.payload.ArticleRequest;
import io.restassured.response.Response;
import api.scripts.*;
import api.dataproviders.ArticleDataProviders;

public class TestArticle2 extends TestSetup {

    private String slugId;

    @Test(dataProvider = "createArticleData", dataProviderClass = ArticleDataProviders.class)
    public void createArticel(Article article) {

        ArticleRequest articleRequest = new ArticleRequest();
        articleRequest.setArticle(article);
        Response res = ArticleEndpoints.createArticle(spec, articleRequest);
        res.then()
                .statusCode(201)
                .log().all();

        slugId = res.jsonPath().getString("article.slug");

        // 读article
        Response res2 = ArticleEndpoints.getArticle(spec, slugId);
        res2.then()
                .statusCode(200)
                .log().all();

        // 写article
        Article article2 = new Article();
        article2.setTitle("abctest11");
        article2.setDescription("abctest2");
        article2.setBody("abctest5");
        article2.setTagList(List.of("abc1"));
        article2.setSlug(slugId);

        ArticleRequest articleRequest2 = new ArticleRequest();
        articleRequest2.setArticle(article2);
        Response res3 = ArticleEndpoints.updateArticle(spec, articleRequest2, slugId);
        res3.then()
                .log().all()
                .statusCode(200);

        slugId = res3.jsonPath().getString("article.slug");
        System.out.println("slugId = " + slugId);

        Response res4 = ArticleEndpoints.getArticle(spec, slugId);
        res4.then()
                .statusCode(200)
                .log().all();

        // 删除文章
        Response res5 = ArticleEndpoints.deleteArticle(spec, slugId);
        res5.then()
                .statusCode(204)
                .log().all();

    }

}
