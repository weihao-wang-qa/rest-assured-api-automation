package api.endpoints;

public class Routes {
    public static String base_url = "https://conduit-api.bondaracademy.com/api";
    public static String login_url = base_url + "/users/login";
    public static String create_article_url = base_url + "/articles/";
    public static String get_article_url = base_url + "/articles/{slugId}";
    public static String put_article_url = base_url + "/articles/{slugId}";
    public static String delete_article_url = base_url + "/articles/{slugId}";

}