
package com.canadaeats;

import java.sql.SQLException;
import java.util.List;

public class ReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    // 1. Display existing reviews for a restaurant
    public List<Review> getReviews(String businessId)
            throws SQLException {

        if (businessId == null || businessId.isBlank()) {
            throw new IllegalArgumentException(
                    "Please select a restaurant.");
        }

        return reviewDAO.getReviewsByBusiness(businessId);
    }

    // 2. Write and save a new review
    public void submitReview(String userId, String businessId,
                             String reviewText) throws SQLException {

        validateUser(userId);
        validateBusiness(businessId);
        validateReviewText(reviewText);

        reviewDAO.addReview(
                userId,
                businessId,
                reviewText.trim()
        );
    }

    // 3. Edit an existing review
    public boolean editReview(String reviewId, String userId,
                              String reviewText) throws SQLException {

        validateUser(userId);
        validateReviewId(reviewId);
        validateReviewText(reviewText);

        // Check that the review belongs to this user
        if (!reviewDAO.isReviewOwner(reviewId, userId)) {
            return false;
        }

        return reviewDAO.updateReview(
                reviewId,
                userId,
                reviewText.trim()
        );
    }

    // 4. Delete an existing review
    public boolean removeReview(String reviewId, String userId)
            throws SQLException {

        validateUser(userId);
        validateReviewId(reviewId);

        // Check that the review belongs to this user
        if (!reviewDAO.isReviewOwner(reviewId, userId)) {
            return false;
        }

        return reviewDAO.deleteReview(reviewId, userId);
    }

    // 5. Check whether a user owns a review
    public boolean canManageReview(String reviewId, String userId)
            throws SQLException {

        if (reviewId == null || reviewId.isBlank()
                || userId == null || userId.isBlank()) {
            return false;
        }

        return reviewDAO.isReviewOwner(reviewId, userId);
    }

    // Validation methods

    private void validateUser(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "You must be logged in to manage reviews.");
        }
    }

    private void validateBusiness(String businessId) {

        if (businessId == null || businessId.isBlank()) {
            throw new IllegalArgumentException(
                    "Please select a restaurant.");
        }
    }

    private void validateReviewId(String reviewId) {

        if (reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException(
                    "A valid review ID is required.");
        }
    }

    private void validateReviewText(String reviewText) {

        if (reviewText == null || reviewText.isBlank()) {
            throw new IllegalArgumentException(
                    "Review cannot be empty.");
        }

        if (reviewText.trim().length() > 4000) {
            throw new IllegalArgumentException(
                    "Review cannot exceed 4000 characters.");
        }
    }
}
