
package com.canadaeats;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReviewApi implements HttpHandler {

    private final ReviewService reviewService = new ReviewService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();

        try {
            if (method.equals("GET")) {
                getReviews(exchange);
                return;
            }

            if (!method.equals("POST")
                    && !method.equals("PUT")
                    && !method.equals("DELETE")) {

                send(exchange, 405,
                        "{\"error\":\"Method not allowed\"}");
                return;
            }

            // Get user ID from the authenticated session
            String userId = AuthApi.authenticatedUserId(exchange);

            if (userId == null) {
                send(exchange, 401,
                        "{\"error\":\"Please log in to manage reviews\"}");
                return;
            }

            String contentType = exchange.getRequestHeaders()
                    .getFirst("Content-Type");

            if (contentType == null ||
                    !contentType.toLowerCase().startsWith(
                            "application/x-www-form-urlencoded")) {
                send(exchange, 415,
                        "{\"error\":\"Unsupported content type\"}");
                return;
            }

            byte[] bytes = exchange.getRequestBody().readNBytes(8193);

            if (bytes.length > 8192) {
                send(exchange, 413,
                        "{\"error\":\"Request too large\"}");
                return;
            }

            Map<String, String> form = parse(
                    new String(bytes, StandardCharsets.UTF_8));

            String businessId = form.getOrDefault("businessId", "");
            String reviewId = form.getOrDefault("reviewId", "");
            String reviewText = form.getOrDefault("reviewText", "");

            switch (method) {
                case "POST" -> {
                    reviewService.submitReview(
                            userId, businessId, reviewText);

                    send(exchange, 201,
                            "{\"message\":\"Review submitted\"}");
                }

                case "PUT" -> {
                    boolean updated = reviewService.editReview(
                            reviewId, userId, reviewText);

                    if (updated) {
                        send(exchange, 200,
                                "{\"message\":\"Review updated\"}");
                    } else {
                        send(exchange, 403,
                                "{\"error\":\"Cannot edit this review\"}");
                    }
                }

                case "DELETE" -> {
                    boolean deleted = reviewService.removeReview(
                            reviewId, userId);

                    if (deleted) {
                        send(exchange, 200,
                                "{\"message\":\"Review deleted\"}");
                    } else {
                        send(exchange, 403,
                                "{\"error\":\"Cannot delete this review\"}");
                    }
                }
            }

        } catch (IllegalArgumentException e) {
            send(exchange, 400,
                    "{\"error\":" + quote(e.getMessage()) + "}");

        } catch (SQLException e) {
            System.err.println("Review database error: " + e.getMessage());

            send(exchange, 500,
                    "{\"error\":\"Unable to process review\"}");
        }
    }

    // Display reviews for a restaurant
    private void getReviews(HttpExchange exchange)
            throws SQLException, IOException {

        Map<String, String> params = parse(
                exchange.getRequestURI().getRawQuery());

        String businessId = params.getOrDefault("businessId", "");

        List<Review> reviews = reviewService.getReviews(businessId);

        String currentUserId =
                AuthApi.authenticatedUserId(exchange);

        // Retrieve usernames for existing reviews
        Map<String, String> usernames = new HashMap<>();

        String sql = """
            SELECT DISTINCT u.USER_ID, u.USERNAME
            FROM USERS u
            JOIN REVIEWS r ON u.USER_ID = r.USER_ID
            WHERE r.BUSINESS_ID = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, businessId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    usernames.put(
                            results.getString("USER_ID"),
                            results.getString("USERNAME"));
                }
            }
        }

        StringBuilder json = new StringBuilder("[");

        boolean first = true;

        for (Review review : reviews) {
            if (!first) {
                json.append(",");
            }

            first = false;

            boolean canManage = currentUserId != null
                    && currentUserId.equals(review.getUserId());

            json.append("{")
                .append("\"id\":")
                .append(quote(review.getReviewId()))
                .append(",\"username\":")
                .append(quote(usernames.getOrDefault(
                        review.getUserId(), "User")))
                .append(",\"text\":")
                .append(quote(review.getReviewText()))
                .append(",\"canManage\":")
                .append(canManage)
                .append("}");
        }

        json.append("]");

        send(exchange, 200, json.toString());
    }

    // Read URL-encoded form or query parameters
    private static Map<String, String> parse(String input) {

        Map<String, String> values = new HashMap<>();

        if (input == null || input.isBlank()) {
            return values;
        }

        for (String part : input.split("&")) {

            String[] pair = part.split("=", 2);

            if (pair.length == 2) {
                values.put(
                        URLDecoder.decode(
                                pair[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(
                                pair[1], StandardCharsets.UTF_8));
            }
        }

        return values;
    }

    // Escape strings for JSON
    private static String quote(String value) {

        if (value == null) return "null";

        StringBuilder result = new StringBuilder("\"");

        for (char c : value.toCharArray()) {

            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");

                default -> {
                    if (c < 32) {
                        result.append(
                                String.format("\\u%04x", (int) c));
                    } else {
                        result.append(c);
                    }
                }
            }
        }

        return result.append("\"").toString();
    }

    private static void send(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        exchange.sendResponseHeaders(status, data.length);

        try (var output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
