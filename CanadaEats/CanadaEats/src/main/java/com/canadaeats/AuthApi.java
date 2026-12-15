
package com.canadaeats;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class AuthApi {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 210000;
    private static final long SESSION_MS = 8 * 60 * 60 * 1000L;

    private static final Map<String, Session> SESSIONS =
            new ConcurrentHashMap<>();

    private record Session(
            String userId,
            String username,
            String role,
            long expiresAt) {
    }

    private AuthApi() {
    }

    // Register a new user
    public static void register(HttpExchange exchange) throws IOException {

        if (!requireMethod(exchange, "POST")) return;

        Map<String, String> form = readForm(exchange);
        if (form == null) return;

        String username = form.getOrDefault("username", "").trim();
        String email = form.getOrDefault("email", "").trim();
        String password = form.getOrDefault("password", "");
        String confirm = form.getOrDefault("confirmPassword", "");

        if (!username.matches("[A-Za-z0-9_]{3,40}")
                || email.length() > 200
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || password.length() < 8
                || password.length() > 128
                || !password.equals(confirm)) {

            send(exchange, 400,
                    "{\"error\":\"Check username, email and passwords\"}");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            int roleId;

            String roleSql =
                    "SELECT ROLE_ID FROM ROLES WHERE ROLE_NAME = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(roleSql)) {

                statement.setString(1, "REGISTERED_USER");

                try (ResultSet rs = statement.executeQuery()) {

                    if (!rs.next()) {
                        send(exchange, 503,
                                "{\"error\":\"Registered user role is not configured\"}");
                        return;
                    }

                    roleId = rs.getInt(1);
                }
            }

            String sql = """
                    INSERT INTO USERS
                    (USER_ID, USERNAME, EMAIL, PASSWORD, ROLE_ID)
                    VALUES (?, ?, ?, ?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, UUID.randomUUID().toString());
                statement.setString(2, username);
                statement.setString(3, email);
                statement.setString(4, hashPassword(password));
                statement.setInt(5, roleId);

                statement.executeUpdate();
            }

            send(exchange, 201, "{\"message\":\"Account created\"}");

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {
                send(exchange, 409,
                        "{\"error\":\"Username already exists\"}");
            } else {
                System.err.println("Registration error: " + e.getMessage());
                send(exchange, 500,
                        "{\"error\":\"Unable to create account\"}");
            }
        }
    }

    // Login using Philip's UserDAO
    public static void login(HttpExchange exchange) throws IOException {

        if (!requireMethod(exchange, "POST")) return;

        Map<String, String> form = readForm(exchange);
        if (form == null) return;

        String username = form.getOrDefault("username", "").trim();
        String password = form.getOrDefault("password", "");

        if (username.isBlank() || password.isEmpty()) {
            send(exchange, 400,
                    "{\"error\":\"Username and password required\"}");
            return;
        }

        try {
            User user = new UserDAO().findByUsername(username);

            if (user == null
                    || !checkPassword(password, user.getPassword())) {

                send(exchange, 401,
                        "{\"error\":\"Invalid username or password\"}");
                return;
            }

            byte[] tokenBytes = new byte[32];
            RANDOM.nextBytes(tokenBytes);

            String token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(tokenBytes);

            SESSIONS.put(token, new Session(
                    user.getUserId(),
                    user.getUsername(),
                    user.getRole(),
                    System.currentTimeMillis() + SESSION_MS
            ));

            String cookie = "CESESSION=" + token
                    + "; HttpOnly; SameSite=Lax; Path=/; Max-Age=28800";

            if ("https".equalsIgnoreCase(
                    exchange.getRequestHeaders().getFirst(
                            "X-Forwarded-Proto"))) {
                cookie += "; Secure";
            }

            exchange.getResponseHeaders().add("Set-Cookie", cookie);

            send(exchange, 200,
                    "{\"username\":" + json(user.getUsername())
                            + ",\"role\":" + json(user.getRole()) + "}");

        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            send(exchange, 500, "{\"error\":\"Unable to sign in\"}");
        }
    }

    // Check whether a user is logged in
    public static void me(HttpExchange exchange) throws IOException {

        if (!requireMethod(exchange, "GET")) return;

        Session session = getSession(exchange);

        if (session == null) {
            send(exchange, 401, "{\"authenticated\":false}");
        } else {
            send(exchange, 200,
                    "{\"authenticated\":true,\"username\":"
                            + json(session.username())
                            + ",\"role\":"
                            + json(session.role()) + "}");
        }
    }

    // Logout
    public static void logout(HttpExchange exchange) throws IOException {

        if (!requireMethod(exchange, "POST")) return;

        String token = cookieToken(exchange);

        if (token != null) {
            SESSIONS.remove(token);
        }

        exchange.getResponseHeaders().add(
                "Set-Cookie",
                "CESESSION=; HttpOnly; SameSite=Lax; Path=/; Max-Age=0"
        );

        send(exchange, 200, "{\"message\":\"Logged out\"}");
    }

    // Used by protected Favourites and review endpoints
    public static String authenticatedUserId(HttpExchange exchange) {

        Session session = getSession(exchange);
        return session == null ? null : session.userId();
    }

    private static Session getSession(HttpExchange exchange) {

        String token = cookieToken(exchange);

        if (token == null) return null;

        Session session = SESSIONS.get(token);

        if (session != null
                && session.expiresAt() <= System.currentTimeMillis()) {

            SESSIONS.remove(token);
            return null;
        }

        return session;
    }

    private static String cookieToken(HttpExchange exchange) {

        String cookies = exchange.getRequestHeaders().getFirst("Cookie");

        if (cookies == null) return null;

        for (String part : cookies.split(";")) {

            String trimmed = part.trim();

            if (trimmed.startsWith("CESESSION=")) {
                return trimmed.substring(10);
            }
        }

        return null;
    }

    private static boolean requireMethod(
            HttpExchange exchange, String method) throws IOException {

        if (exchange.getRequestMethod().equals(method)) {
            return true;
        }

        exchange.getResponseHeaders().set("Allow", method);
        send(exchange, 405, "{\"error\":\"Method not allowed\"}");
        return false;
    }

    private static Map<String, String> readForm(
            HttpExchange exchange) throws IOException {

        byte[] bytes = exchange.getRequestBody().readNBytes(8193);

        if (bytes.length > 8192) {
            send(exchange, 413, "{\"error\":\"Request too large\"}");
            return null;
        }

        Map<String, String> values = new HashMap<>();

        try {
            String body = new String(bytes, StandardCharsets.UTF_8);

            for (String pair : body.split("&")) {

                String[] items = pair.split("=", 2);

                if (items.length == 2) {
                    values.put(
                            URLDecoder.decode(
                                    items[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(
                                    items[1], StandardCharsets.UTF_8)
                    );
                }
            }

        } catch (IllegalArgumentException e) {
            send(exchange, 400, "{\"error\":\"Invalid form data\"}");
            return null;
        }

        return values;
    }

    private static String hashPassword(String password) {

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);

        byte[] hashed = pbkdf2(password, salt);

        return "pbkdf2$" + ITERATIONS
                + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(hashed);
    }

    private static boolean checkPassword(
            String password, String stored) {

        try {
            if (stored == null) return false;

            String[] parts = stored.split("\\$", 4);

            if (parts.length != 4
                    || !parts[0].equals("pbkdf2")
                    || Integer.parseInt(parts[1]) != ITERATIONS) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);

            return MessageDigest.isEqual(
                    pbkdf2(password, salt), expected);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(
            String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, 256);

        try {
            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Password hashing failed", e);

        } finally {
            spec.clearPassword();
        }
    }

    private static String json(String value) {

        if (value == null) return "null";

        return "\"" + value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r") + "\"";
    }

    private static void send(
            HttpExchange exchange, int status, String body)
            throws IOException {

        byte[] data = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        exchange.sendResponseHeaders(status, data.length);

        try (var stream = exchange.getResponseBody()) {
            stream.write(data);
        }
    }
}
