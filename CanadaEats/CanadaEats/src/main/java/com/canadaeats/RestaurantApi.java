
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
import java.util.ArrayList;
import java.util.List;

public class RestaurantApi implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String search = parameter(exchange, "search");
        String province = parameter(exchange, "province");
        String city = parameter(exchange, "city");
        String type = parameter(exchange, "type");

        int limit = positiveNumber(parameter(exchange, "limit"), 30);
        int page = positiveNumber(parameter(exchange, "page"), 1);

        limit = Math.min(limit, 100);

        StringBuilder sql = new StringBuilder("""
            SELECT BUSINESS_ID, BUSINESS_NAME, ADDRESS,
                   CITY, STATE, POSTAL_CODE,
                   BUSINESS_SECTOR, BUSINESS_SUBSECTOR
            FROM BUSINESSES
            WHERE (
                REGEXP_LIKE(BUSINESS_SECTOR,
                    'restaurant|pizza|cafe|coffee|diner|eatery|bakery|bistro|sushi|grill',
                    'i')
                OR REGEXP_LIKE(NAICS_DESCRIPTION,
                    'eating place|restaurant|food service', 'i')
            )
            """);

        List<String> values = new ArrayList<>();

        if (!search.isBlank()) {
            sql.append("""
                AND (
                    INSTR(UPPER(BUSINESS_NAME), UPPER(?)) > 0
                    OR INSTR(UPPER(CITY), UPPER(?)) > 0
                )
                """);
            values.add(search);
            values.add(search);
        }

        if (!province.isBlank()) {
            sql.append(" AND STATE = ?");
            values.add(province);
        }

        if (!city.isBlank()) {
            sql.append(" AND CITY = ?");
            values.add(city);
        }

        if (!type.isBlank()) {
            sql.append(" AND BUSINESS_SECTOR = ?");
            values.add(type);
        }

        sql.append("""
            ORDER BY BUSINESS_NAME, BUSINESS_ID
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        StringBuilder json = new StringBuilder("[");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int index = 1;

            for (String value : values) {
                statement.setString(index++, value);
            }

            statement.setLong(index++, ((long) page - 1) * limit);
            statement.setInt(index, limit);

            try (ResultSet results = statement.executeQuery()) {

                boolean first = true;

                while (results.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{");
                    field(json, "id", results.getString("BUSINESS_ID"));
                    json.append(",");
                    field(json, "name", results.getString("BUSINESS_NAME"));
                    json.append(",");
                    field(json, "address", results.getString("ADDRESS"));
                    json.append(",");
                    field(json, "city", results.getString("CITY"));
                    json.append(",");
                    field(json, "province", results.getString("STATE"));
                    json.append(",");
                    field(json, "postalCode", results.getString("POSTAL_CODE"));
                    json.append(",");
                    field(json, "type", results.getString("BUSINESS_SECTOR"));
                    json.append(",");
                    field(json, "businessSector",
                            results.getString("BUSINESS_SECTOR"));
                    json.append(",");
                    field(json, "businessSubsector",
                            results.getString("BUSINESS_SUBSECTOR"));
                    json.append("}");
                }
            }

            json.append("]");
            send(exchange, 200, json.toString());

        } catch (SQLException e) {
            System.err.println("Restaurant API error: " + e.getMessage());
            send(exchange, 500, "{\"error\":\"Unable to load restaurants\"}");
        }
    }

    private static String parameter(HttpExchange exchange, String key) {

        String query = exchange.getRequestURI().getRawQuery();

        if (query == null) {
            return "";
        }

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);

            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);

            if (name.equals(key)) {
                return parts.length > 1
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        : "";
            }
        }

        return "";
    }

    private static int positiveNumber(String value, int defaultValue) {
        try {
            int number = Integer.parseInt(value);
            return number > 0 ? number : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static void field(StringBuilder json, String key, String value) {
        json.append("\"").append(key).append("\":");
        json.append(quote(value));
    }

    private static String quote(String value) {
        if (value == null) {
            return "null";
        }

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
                        result.append(String.format("\\u%04x", (int) c));
                    } else {
                        result.append(c);
                    }
                }
            }
        }

        return result.append("\"").toString();
    }

    private static void send(HttpExchange exchange, int status, String body)
            throws IOException {

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
