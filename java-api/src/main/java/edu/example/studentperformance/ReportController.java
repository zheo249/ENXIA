package edu.example.studentperformance;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Endpoint REST de informes academicos (HU-06 y HU-04):
 *
 *   GET /reports/students/{id}?format=csv|json
 *       [&statistics=true][&predictions=true][&summary=true]
 *
 * No conoce repositorios, factoria ni microservicios: solo traduce HTTP a una
 * llamada a la fachada y el resultado (o el error) otra vez a HTTP.
 */
public class ReportController implements HttpHandler {
    private static final String PATH_PREFIX = "/reports/students/";

    private final AcademicReportFacade facade;

    public ReportController(AcademicReportFacade facade) {
        this.facade = facade;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendError(exchange, 405, "Method not allowed");
                return;
            }

            String path = exchange.getRequestURI().getPath();
            if (!path.startsWith(PATH_PREFIX)) {
                sendError(exchange, 404, "Route not found");
                return;
            }

            int studentId = Integer.parseInt(path.substring(PATH_PREFIX.length()));
            String rawQuery = exchange.getRequestURI().getRawQuery();
            String format = queryParameter(rawQuery, "format");
            ReportOptions options = new ReportOptions(
                    isEnabled(rawQuery, "statistics"),
                    isEnabled(rawQuery, "predictions"),
                    isEnabled(rawQuery, "summary"));

            GeneratedReport report = facade.generateReport(studentId, format, options);
            sendReport(exchange, report);

        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid student identifier");
        } catch (IllegalArgumentException exception) {
            // Formato ausente o no admitido (lo decide ReportFactory).
            sendError(exchange, 400, exception.getMessage());
        } catch (NotFoundException exception) {
            sendError(exchange, 404, exception.getMessage());
        } catch (ReportGenerationException exception) {
            exception.printStackTrace();
            sendError(exchange, 503, exception.getMessage());
        } catch (DataAccessException exception) {
            exception.printStackTrace();
            sendError(exchange, 503, "Database is unavailable");
        }
    }

    private void sendReport(HttpExchange exchange, GeneratedReport report) throws IOException {
        byte[] body = report.getContent().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", report.getContentType() + "; charset=utf-8");
        // "attachment" hace que el navegador lo descargue en lugar de mostrarlo.
        exchange.getResponseHeaders().set("Content-Disposition",
                "attachment; filename=\"" + report.getFileName() + "\"");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        byte[] body = error.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    // Devuelve el valor de un parametro de la query (?format=csv) o null si no esta.
    private String queryParameter(String rawQuery, String name) {
        if (rawQuery == null) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue[0].equals(name)) {
                return keyValue.length > 1
                        ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8)
                        : "";
            }
        }
        return null;
    }

    // true solo si el parametro vale "true"; si falta o tiene otro valor, esta desactivado.
    private boolean isEnabled(String rawQuery, String name) {
        return "true".equalsIgnoreCase(queryParameter(rawQuery, name));
    }
}