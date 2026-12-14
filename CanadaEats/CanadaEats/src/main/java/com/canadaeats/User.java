package com.canadaeats;

/**
 * A Canada Eats user, matching a row in the USERS table.
 * The role name comes from the ROLES table.
 *
 * @author Philip Boyd
 */
public class User {

    private final String userId;
    private final String username;
    private final String email;
    private final String password;
    private final String role;

    public User(String userId, String username, String email, String password, String role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
