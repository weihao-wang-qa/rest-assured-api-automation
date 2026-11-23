package api.testdata;

import api.payload.requests.Article;

/** Represents the create and update data for one Article CRUD test scenario. */
public class ArticleCrudData {
    private Article createArticle;
    private Article updateArticle;

    public Article getCreateArticle() {
        return createArticle;
    }

    public void setCreateArticle(Article createArticle) {
        this.createArticle = createArticle;
    }

    public Article getUpdateArticle() {
        return updateArticle;
    }

    public void setUpdateArticle(Article updateArticle) {
        this.updateArticle = updateArticle;
    }
}
