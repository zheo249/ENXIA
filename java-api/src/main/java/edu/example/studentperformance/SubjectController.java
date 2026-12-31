package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class SubjectController implements HttpHandler {

    private final SubjectService service;
    private final Gson gson;

    public SubjectController(SubjectService service) {
        this.service = service;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            Integer id = extractId(path);

            if (path != null && path.matches("^/api/subjects/[^/]+/?$") && id == null) {
                sendError(exchange, 400, "Identificador de asignatura no válido");
                return;
            }

            if (id == null) {
                if ("GET".equals(method)) {
                    sendJson(exchange, 200, gson.toJson(service.getAllSubjects()));
                    return;
                }
                if ("POST".equals(method)) {
                    Subject subject = readBody(exchange);
                    Subject created = service.createSubject(subject);
                    sendJson(exchange, 201, gson.toJson(created));
                    return;
                }
                sendError(exchange, 405, "Método no permitido");
                return;
            }

            switch (method) {
                case "GET" -> sendJson(exchange, 200, gson.toJson(service.getSubject(id)));
                case "PUT" -> {
                    Subject subject = readBody(exchange);
                    Subject updated = service.updateSubject(id, subject);
                    sendJson(exchange, 200, gson.toJson(updated));
                }
                case "DELETE" -> {
                    service.deleteSubject(id);
                    sendNoContent(exchange);
                }
                default -> sendError(exchange, 405, "Método no permitido");
            }
        } catch (JsonParseException exception) {
            sendError(exchange, 400, "Los datos enviados no son válidos");
        } catch (IllegalArgumentException exception) {
            sendError(exchange, 400, exception.getMessage());
        } catch (NotFoundException exception) {
            sendError(exchange, 404, exception.getMessage());
        } catch (ConflictException exception) {
            sendError(exchange, 409, exception.getMessage());
        } catch (DataAccessException exception) {
            exception.printStackTrace();
            sendError(exchange, 503, "Database is unavailable");
        }
    }

    private Integer extractId(String path) {
        if (path == null) {
            return null;
        }
        String normalized = path.endsWith("/") && path.length() > 1
                ? path.substring(0, path.length() - 1)
                : path;
        if ("/api/subjects".equals(normalized)) {
            return null;
        }
        String prefix = "/api/subjects/";
        if (!normalized.startsWith(prefix)) {
            return null;
        }
        String rawId = normalized.substring(prefix.length());
        if (rawId.contains("/")) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(rawId);
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private Subject readBody(HttpExchange exchange) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8)) {
            return gson.fromJson(reader, Subject.class);
        }
    }

    private void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        String safeMessage = message == null ? "" : message;
        String json = gson.toJson(Map.of("error", safeMessage));
        sendJson(exchange, status, json);
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}