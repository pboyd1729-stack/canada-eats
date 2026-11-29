package com.canadaeats;

import java.util.HashMap;
import java.util.Map;

/**
 * Checks a username and password against the list of users.
 *
 * @author Philip Boyd
 */
public class LoginService {

    private final Map<String, User> users = new HashMap<>();

    public LoginService() {
        // Hardcoded test users until the database is connected
        users.put("admin", new User("admin", "admin123", "ADMIN"));
        users.put("jsmith", new User("jsmith", "password123", "USER"));
    }

    /**
     * Returns the user if the username and password match, otherwise null.
     */
    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
}
