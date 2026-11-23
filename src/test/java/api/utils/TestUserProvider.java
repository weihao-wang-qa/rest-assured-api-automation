package api.utils;

import api.payload.User;
import api.payload.LoginRequest;
import io.github.cdimascio.dotenv.Dotenv;

public final class TestUserProvider {
    private static final Dotenv ENV = Dotenv.configure()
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

    public static LoginRequest getLoginRequest(String userName) {

        if ("admin".equals(userName)) {
            String email = ENV.get("ADMIN_EMAIL");
            String password = ENV.get("ADMIN_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user1".equals(userName)) {
            String email = ENV.get("USER1_EMAIL");
            String password = ENV.get("USER1_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user2".equals(userName)) {
            String email = ENV.get("USER2_EMAIL");
            String password = ENV.get("USER2_PASSWORD");
            return createLoginRequest(email, password);
        } else {
            throw new IllegalArgumentException("Unknown test user: " + userName);
        }

    }
}
