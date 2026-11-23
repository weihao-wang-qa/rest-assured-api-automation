package api.endpoints;

import io.github.cdimascio.dotenv.Dotenv;

public final class ApiRoutes {
    private static final Dotenv ENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static final String BASE_URL = requiredValue("BASE_URL");
    public static final String LOGIN = "/users/login";
    public static final String CREATE_ARTICLE = "/articles";
    public static final String GET_ARTICLE = "/articles/{slug}";
    public static final String UPDATE_ARTICLE = "/articles/{slug}";
    public static final String DELETE_ARTICLE = "/articles/{slug}";

    private ApiRoutes() {
        // Utility class.
    }

    private static String requiredValue(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = ENV.get(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }

}
