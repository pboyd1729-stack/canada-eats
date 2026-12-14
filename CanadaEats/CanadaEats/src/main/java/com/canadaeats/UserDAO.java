package com.canadaeats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Reads and adds users in the USERS table, with their role name from ROLES.
 *
 * @author Philip Boyd
 */
public class UserDAO {

    private static final String FIND_BY_USERNAME = """
            SELECT u.USER_ID, u.USERNAME, u.EMAIL, u.PASSWORD, r.ROLE_NAME
            FROM STATS_DB.USERS u
            LEFT JOIN STATS_DB.ROLES r ON u.ROLE_ID = r.ROLE_ID
            WHERE u.USERNAME = ?
            """;

    // Highest number used in IDs like U001 or U101, plus one.
    private static final String NEXT_USER_NUMBER = """
            SELECT NVL(MAX(TO_NUMBER(SUBSTR(USER_ID, 2))), 0) + 1
            FROM STATS_DB.USERS
            WHERE REGEXP_LIKE(USER_ID, '^U[0-9]+$')
            """;

    // New accounts get the role named 'User'.
    private static final String INSERT_USER = """
            INSERT INTO STATS_DB.USERS (USER_ID, USERNAME, EMAIL, PASSWORD, ROLE_ID)
            VALUES (?, ?, ?, ?,
                    (SELECT ROLE_ID FROM STATS_DB.ROLES WHERE ROLE_NAME = 'User'))
            """;

    /**
     * Returns the user with this username, or null if there is none.
     */
    public User findByUsername(String username) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_USERNAME)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getString("USER_ID"),
                        rs.getString("USERNAME"),
                        rs.getString("EMAIL"),
                        rs.getString("PASSWORD"),
                        rs.getString("ROLE_NAME"));
            }
        }
    }

    /**
     * Adds a new user with the 'User' role and returns the new USER_ID.
     */
    public String createUser(String username, String email, String password) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String userId = nextUserId(conn);

            try (PreparedStatement stmt = conn.prepareStatement(INSERT_USER)) {
                stmt.setString(1, userId);
                stmt.setString(2, username);
                stmt.setString(3, email);
                stmt.setString(4, password);
                stmt.executeUpdate();
            }
            return userId;
        }
    }

    /**
     * Builds the next ID in the same style as the sample data, e.g. U102.
     */
    private String nextUserId(Connection conn) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(NEXT_USER_NUMBER);
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return String.format("U%03d", rs.getInt(1));
        }
    }
}
