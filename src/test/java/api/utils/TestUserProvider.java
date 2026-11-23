package api.utils;

import api.payload.requests.User;
import api.payload.requests.LoginRequest;
import io.github.cdimascio.dotenv.Dotenv;

public final class TestUserProvider {
    private static final Dotenv ENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private TestUserProvider() {
        // Utility class.
    }

    private static LoginRequest createLoginRequest(String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUser(user);
        return loginRequest;

    }

    private static String requireEnv(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            value = ENV.get(key);
        }

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing or blank required environment variable: " + key);
        }

        return value;
    }

    public static LoginRequest getLoginRequest(String userName) {

        if ("admin".equals(userName)) {
            String email = requireEnv("ADMIN_EMAIL");
            String password = requireEnv("ADMIN_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user1".equals(userName)) {
            String email = requireEnv("USER1_EMAIL");
            String password = requireEnv("USER1_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user2".equals(userName)) {
            String email = requireEnv("USER2_EMAIL");
            String password = requireEnv("USER2_PASSWORD");
            return createLoginRequest(email, password);
        } else {
            throw new IllegalArgumentException("Unknown test user: " + userName);
        }

    }
}
