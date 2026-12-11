package com.canadaeats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Reads users from the USERS table, with their role name from ROLES.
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
}
