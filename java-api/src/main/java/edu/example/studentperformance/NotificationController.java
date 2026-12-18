/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 *
 * @author Acer
 */
public class NotificationController implements HttpHandler {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            List<AcademicEvent> events = notificationRepository.findAll();

            StringBuilder json = new StringBuilder("[");
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

            for (int i = 0; i < events.size(); i++) {
                AcademicEvent event = events.get(i);

                if (i > 0) {
                    json.append(",");
                }

                json.append("{")
                    .append("\"type\":\"").append(event.getType().name()).append("\",")
                    .append("\"studentId\":").append(event.getStudentId()).append(",")
                    .append("\"description\":\"")
                    .append(escapeJson(event.getDescription())).append("\",")
                    .append("\"dateTime\":\"")
                    .append(event.getDateTime().format(formatter)).append("\"")
                    .append("}");
            }

            json.append("]");

            byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8");

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin", "*");

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }

        } catch (RuntimeException exception) {
            System.err.println("Error al consultar notificaciones:");
            exception.printStackTrace();
            byte[] response = "{\"error\":\"Could not load notifications\"}"
                    .getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8");

            exchange.sendResponseHeaders(500, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        }
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
