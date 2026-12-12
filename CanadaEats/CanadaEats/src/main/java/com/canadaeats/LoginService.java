package com.canadaeats;

import java.sql.SQLException;

/**
 * Checks logins and creates new accounts using the USERS table.
 *
 * @author Philip Boyd
 */
public class LoginService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserDAO userDAO;

    public LoginService() {
        this(new UserDAO());
    }

    /**
     * Lets a test pass in its own UserDAO.
     */
    public LoginService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Returns the user if the username and password match, otherwise null.
     */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim());
        if (user != null && password.equals(user.getPassword())) {
            return user;
        }
        return null;
    }

    /**
     * Creates a new account and returns it.
     * Throws IllegalArgumentException with a message the user can read
     * if something they typed is not accepted.
     */
    public User register(String username, String email, String password) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        if (userDAO.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }

        userDAO.createUser(cleanUsername, cleanEmail, password);
        return userDAO.findByUsername(cleanUsername);
    }
}
