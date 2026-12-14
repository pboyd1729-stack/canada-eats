
package com.canadaeats;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

public class WebServer {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        // Check if the Java server is running
        server.createContext("/api/health", exchange -> {
            sendResponse(exchange, 200, "{\"status\":\"ok\"}");
        });

        // Check the Oracle database connection
        server.createContext("/api/db-check", exchange -> {
            try (Connection connection = DatabaseConnection.getConnection()) {
                sendResponse(exchange, 200,
                        "{\"database\":\"connected\"}");
            } catch (SQLException e) {
                System.err.println("Oracle connection failed: " + e.getMessage());
                sendResponse(exchange, 503,
                        "{\"database\":\"unavailable\"}");
            }
        });

        // Serve the frontend files
        server.createContext("/", exchange -> {

            String requested = exchange.getRequestURI().getPath();

            if (requested.equals("/")) {
                requested = "/index.html";
            }

            String filename = requested.substring(1);

            // Only allow frontend files in the project root
            if (filename.contains("/")
                    || filename.contains("\\")
                    || filename.startsWith(".")
                    || !filename.matches("[A-Za-z0-9_-]+\\.(html|js|css|png|jpg|jpeg|svg|ico)")) {
                sendResponse(exchange, 404, "Not found");
                return;
            }

            Path file = Path.of(System.getProperty("user.dir"))
                    .resolve(filename);

            if (!Files.isRegularFile(file)) {
                sendResponse(exchange, 404, "File not found");
                return;
            }

            String type = "text/plain";

            if (filename.endsWith(".html")) type = "text/html";
            if (filename.endsWith(".css")) type = "text/css";
            if (filename.endsWith(".js")) type = "application/javascript";
            if (filename.endsWith(".png")) type = "image/png";
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) type = "image/jpeg";
            if (filename.endsWith(".svg")) type = "image/svg+xml";
            if (filename.endsWith(".ico")) type = "image/x-icon";

            byte[] content = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, content.length);

            try (var output = exchange.getResponseBody()) {
                output.write(content);
            }
        });

        server.start();
        System.out.println("Canada Eats running on port 8080");
    }

    private static void sendResponse(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] content = message.getBytes(
                java.nio.charset.StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, content.length);

        try (var output = exchange.getResponseBody()) {
            output.write(content);
        }
    }
}
