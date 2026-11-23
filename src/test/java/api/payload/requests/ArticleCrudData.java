package api.payload.requests;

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
