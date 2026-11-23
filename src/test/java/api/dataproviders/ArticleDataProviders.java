package api.dataproviders;

import java.util.List;

import org.testng.annotations.DataProvider;
import api.payload.requests.ArticleCrudData;
import api.utils.JsonDataReader;

public class ArticleDataProviders {
    @DataProvider(name = "createArticleData")
    public static Object[][] createArticleData() {
        List<ArticleCrudData> crudDataList = JsonDataReader.readList(
                "articles/article.json",
                ArticleCrudData.class);

        return crudDataList.stream()
                .map(crudData -> new Object[] { crudData })
                .toArray(Object[][]::new);
    }
}
