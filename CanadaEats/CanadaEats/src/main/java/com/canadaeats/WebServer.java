
package com.canadaeats;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

public class WebServer {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);
        // User authentication
server.createContext("/api/register", AuthApi::register);
server.createContext("/api/login", AuthApi::login);
server.createContext("/api/me", AuthApi::me);
server.createContext("/api/logout", AuthApi::logout);
        // User Favourites
server.createContext("/api/favourites", new FavouritesApi());
        // Restaurant search API
server.createContext("/api/restaurants", new RestaurantApi());
        // Restaurant reviews API
server.createContext("/api/reviews", new ReviewApi());

        // Test Java server
        server.createContext("/api/health", exchange -> {
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        // Test Oracle connection
        server.createContext("/api/db-check", exchange -> {
            try (Connection connection =
                         DatabaseConnection.getConnection()) {

                sendJson(exchange, 200,
                        "{\"database\":\"connected\"}");

            } catch (SQLException e) {

                System.err.println("Database error: " + e.getMessage());

                sendJson(exchange, 503,
                        "{\"database\":\"unavailable\"}");
            }
        });

        // Display website files
        server.createContext("/", exchange -> {

            String requested = exchange.getRequestURI().getPath();

            if (requested.equals("/")) {
                requested = "/index.html";
            }

            String filename = requested.substring(1);

            // Allow only frontend files
            if (!filename.matches(
                    "[A-Za-z0-9_-]+\\.(html|css|js|png|jpg|jpeg|svg|ico)")) {
                sendJson(exchange, 404,
                        "{\"error\":\"Not found\"}");
                return;
            }

            Path file = Path.of(System.getProperty("user.dir"))
                    .resolve(filename);

            if (!Files.isRegularFile(file)) {
                sendJson(exchange, 404,
                        "{\"error\":\"File not found\"}");
                return;
            }

            String contentType = "text/plain";

            if (filename.endsWith(".html")) {
                contentType = "text/html";
            } else if (filename.endsWith(".css")) {
                contentType = "text/css";
            } else if (filename.endsWith(".js")) {
                contentType = "application/javascript";
            } else if (filename.endsWith(".png")) {
                contentType = "image/png";
            } else if (filename.endsWith(".jpg")
                    || filename.endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (filename.endsWith(".svg")) {
                contentType = "image/svg+xml";
            } else if (filename.endsWith(".ico")) {
                contentType = "image/x-icon";
            }

            byte[] data = Files.readAllBytes(file);

            exchange.getResponseHeaders().set(
                    "Content-Type", contentType);

            exchange.sendResponseHeaders(200, data.length);

            try (var output = exchange.getResponseBody()) {
                output.write(data);
            }
        });

        server.start();
        System.out.println("Canada Eats running on port 8080");
    }

    private static void sendJson(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json");

        exchange.sendResponseHeaders(status, data.length);

        try (var output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
