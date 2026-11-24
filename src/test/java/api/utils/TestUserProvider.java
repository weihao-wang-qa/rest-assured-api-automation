package api.utils;

import api.payload.requests.User;
import api.payload.requests.LoginRequest;

public final class TestUserProvider {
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
            String email = CommonUtils.requiredValue("ADMIN_EMAIL");
            String password = CommonUtils.requiredValue("ADMIN_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user1".equals(userName)) {
            String email = CommonUtils.requiredValue("USER1_EMAIL");
            String password = CommonUtils.requiredValue("USER1_PASSWORD");
            return createLoginRequest(email, password);
        } else if ("user2".equals(userName)) {
            String email = CommonUtils.requiredValue("USER2_EMAIL");
            String password = CommonUtils.requiredValue("USER2_PASSWORD");
            return createLoginRequest(email, password);
        } else {
            throw new IllegalArgumentException("Unknown test user: " + userName);
        }

    }
}
