package api.utils;

import api.payload.User;
import api.payload.UserObject;
import io.github.cdimascio.dotenv.Dotenv;

public class GetUser {
    private static final Dotenv ENV = Dotenv.configure()
            .load();

    private GetUser() {
        // Utility class.
    }

    protected static UserObject returnUser(String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);

        UserObject userObject = new UserObject();
        userObject.setUser(user);
        return userObject;

    }

    public static UserObject getUser(String userName) {

        if ("admin".equals(userName)) {
            String email = ENV.get("ADMIN_EMAIL");
            String password = ENV.get("ADMIN_PASSWORD");
            return returnUser(email, password);
        } else if ("user1".equals(userName)) {
            String email = ENV.get("USER1_EMAIL");
            String password = ENV.get("USER1_PASSWORD");
            return returnUser(email, password);
        } else if ("user2".equals(userName)) {
            String email = ENV.get("USER2_EMAIL");
            String password = ENV.get("USER2_PASSWORD");
            return returnUser(email, password);
        } else {
            throw new IllegalArgumentException("Unknown test user: " + userName);
        }

    }
}
