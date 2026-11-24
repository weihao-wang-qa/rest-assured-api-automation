package api.utils;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import api.payload.requests.Article;
import api.payload.responses.ArticleResponse;
import api.payload.responses.ArticleResponseBody;
import io.restassured.response.Response;

/** Reusable assertions for API responses. */
public final class AssertUtils {
    private AssertUtils() {
        // Utility class.
    }

    /** Verifies the response contains an article matching the request and author. */
    public static void assertArticleResponse(
            int statusCode, Response response, Article article, String userName) {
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
