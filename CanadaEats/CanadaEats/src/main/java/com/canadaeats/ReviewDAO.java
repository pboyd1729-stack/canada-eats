
package com.canadaeats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // 1. Retrieve reviews for a restaurant
    public List<Review> getReviewsByBusiness(String businessId)
            throws SQLException {

        List<Review> reviews = new ArrayList<>();

        String sql = """
            SELECT REVIEW_ID, USER_ID, BUSINESS_ID, REVIEW_TEXT
            FROM STATS_DB.REVIEWS
            WHERE BUSINESS_ID = ?
            ORDER BY REVIEW_ID DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, businessId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                        rs.getString("REVIEW_ID"),
                        rs.getString("USER_ID"),
                        rs.getString("BUSINESS_ID"),
                        rs.getString("REVIEW_TEXT")
                    ));
                }
            }
        }

        return reviews;
    }

    // 2. Save a new review
    public void addReview(String userId, String businessId,
                          String reviewText) throws SQLException {

        String sql = """
            INSERT INTO STATS_DB.REVIEWS
                (REVIEW_ID, USER_ID, BUSINESS_ID, REVIEW_TEXT)
            VALUES
                (TO_CHAR(STATS_DB.REVIEW_ID_SEQ.NEXTVAL), ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.setString(2, businessId);
            stmt.setString(3, reviewText);

            stmt.executeUpdate();
        }
    }

    // 3. Check whether the user owns the review
    public boolean isReviewOwner(String reviewId, String userId)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM STATS_DB.REVIEWS
            WHERE REVIEW_ID = ?
              AND USER_ID = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reviewId);
            stmt.setString(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 1;
                }
            }
        }

        return false;
    }

    // 4. Update an existing review
    public boolean updateReview(String reviewId, String userId,
                                String reviewText) throws SQLException {

        String sql = """
            UPDATE STATS_DB.REVIEWS
            SET REVIEW_TEXT = ?
            WHERE REVIEW_ID = ?
              AND USER_ID = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reviewText);
            stmt.setString(2, reviewId);
            stmt.setString(3, userId);

            return stmt.executeUpdate() == 1;
        }
    }

    // 5. Delete an existing review
    public boolean deleteReview(String reviewId, String userId)
            throws SQLException {

        String sql = """
            DELETE FROM STATS_DB.REVIEWS
            WHERE REVIEW_ID = ?
              AND USER_ID = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reviewId);
            stmt.setString(2, userId);

            return stmt.executeUpdate() == 1;
        }
    }
}
