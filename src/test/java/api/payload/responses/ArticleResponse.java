package api.payload.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ArticleResponse {
    private ArticleResponseBody article;

    public ArticleResponseBody getArticle() {
        return article;
    }

    public void setArticle(ArticleResponseBody article) {
        this.article = article;
    }

}
