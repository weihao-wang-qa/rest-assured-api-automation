package api.dataproviders;

import java.util.List;

import org.testng.annotations.DataProvider;

import api.payload.Article;
import api.utils.JsonDataReader;

public class ArticleDataProviders {
    @DataProvider(name = "createArticleData")
    public static Object[][] createArticleData() {
        List<Article> articles = JsonDataReader.readList(
                "articles/article.json",
                Article.class);

        return articles.stream()
                .map(article -> new Object[] { article })
                .toArray(Object[][]::new);
    }
}
