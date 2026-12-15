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

public class FavouritesApi implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if (!method.equals("GET") && !method.equals("POST")
                && !method.equals("DELETE")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        // Only users with a valid server-side login session can access favourites.
        String userId = AuthApi.authenticatedUserId(exchange);
        if (userId == null) {
            send(exchange, 401, "{\"error\":\"Please log in\"}");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (method.equals("GET")) {
                listFavourites(exchange, connection, userId);
                return;
            }

            String businessId;
            try {
                businessId = readBusinessId(exchange);
            } catch (IllegalArgumentException e) {
                send(exchange, 400, "{\"error\":\"Invalid business ID\"}");
                return;
            }

            if (businessId.isBlank() || businessId.length() > 100) {
                send(exchange, 400, "{\"error\":\"Invalid business ID\"}");
                return;
            }

            if (method.equals("POST")) {
                addFavourite(exchange, connection, userId, businessId);
            } else {
                removeFavourite(exchange, connection, userId, businessId);
            }
        } catch (SQLException e) {
            System.err.println("Favourites database error: " + e.getMessage());
            send(exchange, 500, "{\"error\":\"Unable to update Favourites\"}");
        }
    }

    private static void listFavourites(HttpExchange exchange,
                                       Connection connection,
                                       String userId)
            throws SQLException, IOException {
        String sql = """
                SELECT b.BUSINESS_ID, b.BUSINESS_NAME, b.CITY,
                       b.STATE, b.ADDRESS, b.BUSINESS_SECTOR
                FROM FAVOURITES f
                JOIN BUSINESSES b ON f.BUSINESS_ID = b.BUSINESS_ID
                WHERE f.USER_ID = ?
                ORDER BY b.BUSINESS_NAME, b.BUSINESS_ID
                """;

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    if (!first) json.append(',');
                    first = false;

                    json.append('{')
                            .append("\"id\":").append(quote(rs.getString("BUSINESS_ID")))
                            .append(",\"name\":").append(quote(rs.getString("BUSINESS_NAME")))
                            .append(",\"city\":").append(quote(rs.getString("CITY")))
                            .append(",\"province\":").append(quote(rs.getString("STATE")))
                            .append(",\"address\":").append(quote(rs.getString("ADDRESS")))
                            .append(",\"type\":").append(quote(rs.getString("BUSINESS_SECTOR")))
                            .append('}');
                }
            }
        }

        json.append(']');
        send(exchange, 200, json.toString());
    }

    private static void addFavourite(HttpExchange exchange,
                                     Connection connection,
                                     String userId, String businessId)
            throws SQLException, IOException {
        try (PreparedStatement check = connection.prepareStatement(
                "SELECT 1 FROM BUSINESSES WHERE BUSINESS_ID = ?")) {
            check.setString(1, businessId);

            try (ResultSet rs = check.executeQuery()) {
                if (!rs.next()) {
                    send(exchange, 404, "{\"error\":\"Restaurant not found\"}");
                    return;
                }
            }
        }

        String sql = """
                MERGE INTO FAVOURITES f
                USING (SELECT ? AS USER_ID, ? AS BUSINESS_ID FROM dual) src
                ON (f.USER_ID = src.USER_ID AND f.BUSINESS_ID = src.BUSINESS_ID)
                WHEN NOT MATCHED THEN
                  INSERT (USER_ID, BUSINESS_ID)
                  VALUES (src.USER_ID, src.BUSINESS_ID)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);
            statement.setString(2, businessId);
            statement.executeUpdate();
        }

        send(exchange, 200, "{\"message\":\"Saved to Favourites\"}");
    }

    private static void removeFavourite(HttpExchange exchange,
                                        Connection connection,
                                        String userId, String businessId)
            throws SQLException, IOException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM FAVOURITES WHERE USER_ID = ? AND BUSINESS_ID = ?")) {
            statement.setString(1, userId);
            statement.setString(2, businessId);
            statement.executeUpdate();
        }

        send(exchange, 200, "{\"message\":\"Removed from Favourites\"}");
    }

    private static String readBusinessId(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(4097);
        if (bytes.length > 4096) return "";

        String body = new String(bytes, StandardCharsets.UTF_8);
        for (String part : body.split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2
                    && URLDecoder.decode(pair[0], StandardCharsets.UTF_8)
                            .equals("businessId")) {
                return URLDecoder.decode(pair[1], StandardCharsets.UTF_8).trim();
            }
        }
        return "";
    }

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
                    if (c < 32) result.append(String.format("\\u%04x", (int) c));
                    else result.append(c);
                }
            }
        }
        return result.append('"').toString();
    }

    private static void send(HttpExchange exchange, int status, String json)
            throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, data.length);
        try (var output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
