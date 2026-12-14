
package com.canadaeats;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class ReviewDemo {

    public static void main(String[] args) {

        ReviewService service = new ReviewService();

        String userId = "U001";
        String otherUserId = "U002";
        String businessId = "1268";

        String reviewText = "Excellent food and friendly service. "
                + UUID.randomUUID();

        String updatedText = "Great food and excellent customer service.";

        try {

            System.out.println("=== REVIEW MANAGEMENT TEST ===");

            // Test 1: Add a review
            System.out.println("\nTest 1: Add review");

            service.submitReview(userId, businessId, reviewText);

            // Test 2: Retrieve reviews
            System.out.println("\nTest 2: Retrieve reviews");

            List<Review> reviews = service.getReviews(businessId);

            String reviewId = null;

            for (Review review : reviews) {

                System.out.println("Review ID: " + review.getReviewId());
                System.out.println("User ID: " + review.getUserId());
                System.out.println("Review: " + review.getReviewText());

                if (reviewText.equals(review.getReviewText())
                        && userId.equals(review.getUserId())) {

                    reviewId = review.getReviewId();
                }
            }

            if (reviewId == null) {
                System.out.println("FAIL: New review not found.");
                return;
            }

            System.out.println("PASS: Review added and retrieved.");

            // Test 3: Verify review ownership
            System.out.println("\nTest 3: Review ownership");

            boolean owner = service.canManageReview(reviewId, userId);

            boolean otherOwner =
                    service.canManageReview(reviewId, otherUserId);

            printResult("Correct owner recognized", owner);

            printResult("Other user rejected", !otherOwner);

            // Test 4: Unauthorized editing
            System.out.println("\nTest 4: Unauthorized editing");

            boolean unauthorizedEdit = service.editReview(
                    reviewId, otherUserId, "Unauthorized change");

            printResult("Unauthorized edit prevented",
                    !unauthorizedEdit);

            // Test 5: Edit review
            System.out.println("\nTest 5: Edit review");

            boolean edited = service.editReview(
                    reviewId, userId, updatedText);

            boolean updateVerified = service.getReviews(businessId)
                    .stream()
                    .anyMatch(r -> r.getUserId().equals(userId)
                            && updatedText.equals(r.getReviewText()));

            printResult("Review updated", edited && updateVerified);

            // Test 6: Unauthorized deletion
            System.out.println("\nTest 6: Unauthorized deletion");

            boolean unauthorizedDelete =
                    service.removeReview(reviewId, otherUserId);

            printResult("Unauthorized deletion prevented",
                    !unauthorizedDelete);

            // Test 7: Delete review
            System.out.println("\nTest 7: Delete review");

            boolean deleted = service.removeReview(reviewId, userId);

            final String deletedReviewId = reviewId;

            boolean stillExists = service.getReviews(businessId)
                    .stream()
                    .anyMatch(r -> deletedReviewId.equals(r.getReviewId()));

            printResult("Review deleted", deleted && !stillExists);

            // Test 8: Empty review validation
            System.out.println("\nTest 8: Empty review validation");

            try {
                service.submitReview(userId, businessId, "   ");
                printResult("Empty review rejected", false);

            } catch (IllegalArgumentException e) {
                printResult("Empty review rejected", true);
                System.out.println(e.getMessage());
            }

            // Test 9: Review length validation
            System.out.println("\nTest 9: Review length validation");

            try {
                service.submitReview(
                        userId, businessId, "A".repeat(4001));

                printResult("Oversized review rejected", false);

            } catch (IllegalArgumentException e) {
                printResult("Oversized review rejected", true);
                System.out.println(e.getMessage());
            }

            // Test 10: Missing user validation
            System.out.println("\nTest 10: Missing user validation");

            try {
                service.submitReview("", businessId, "Test review");

                printResult("Missing user rejected", false);

            } catch (IllegalArgumentException e) {
                printResult("Missing user rejected", true);
                System.out.println(e.getMessage());
            }

            System.out.println("\n=== TESTING COMPLETE ===");

        } catch (SQLException e) {

            System.out.println("Database error during testing.");
            e.printStackTrace();

        } catch (Exception e) {

            System.out.println("Unexpected error during testing.");
            e.printStackTrace();
        }
    }

    private static void printResult(String test, boolean passed) {

        System.out.println((passed ? "PASS: " : "FAIL: ") + test);
    }
}
