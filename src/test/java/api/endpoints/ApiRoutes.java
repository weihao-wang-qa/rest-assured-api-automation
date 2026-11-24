package api.endpoints;

import api.utils.CommonUtils;

public final class ApiRoutes {
    public static final String BASE_URL = CommonUtils.requiredValue("BASE_URL");
    public static final String LOGIN = "/users/login";
    public static final String CREATE_ARTICLE = "/articles";
    public static final String GET_ARTICLE = "/articles/{slug}";
    public static final String UPDATE_ARTICLE = "/articles/{slug}";
    public static final String DELETE_ARTICLE = "/articles/{slug}";

    private ApiRoutes() {
        // Utility class.
    }

}
