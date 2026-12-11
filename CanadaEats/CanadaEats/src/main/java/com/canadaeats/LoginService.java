package com.canadaeats;

import java.sql.SQLException;

/**
 * Checks a username and password against the USERS table.
 *
 * @author Philip Boyd
 */
public class LoginService {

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
}
