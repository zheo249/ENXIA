package edu.example.studentperformance.integration;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentIntegrationTest {

    private static final String BASE =
            System.getenv().getOrDefault("JAVA_API_URL", "http://localhost:8080");

    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Test
    void createdStudentAppearsInList() throws Exception {   // 001
        // Arrange
        String name = "Ana-" + UUID.randomUUID();
        JsonObject body = new JsonObject();
        body.addProperty("name", "   " + name + "   ");

        // Act
        HttpResponse<String> created = send("POST", "/api/students", body.toString());

        // Assert
        assertEquals(201, created.statusCode(), created.body());
        JsonObject student = JsonParser.parseString(created.body()).getAsJsonObject();
        int id = student.get("id").getAsInt();
        try {
            assertTrue(id > 0);
            assertEquals(name, student.get("name").getAsString());

            HttpResponse<String> list = send("GET", "/api/students", null);
            assertEquals(200, list.statusCode(), list.body());

            boolean found = false;
            for (JsonElement element : JsonParser.parseString(list.body()).getAsJsonArray()) {
                JsonObject item = element.getAsJsonObject();
                if (item.get("id").getAsInt() == id) {
                    assertEquals(name, item.get("name").getAsString());
                    found = true;
                }
            }
            assertTrue(found, "El estudiante creado no aparece en la lista");
        } finally {
            assertEquals(204, send("DELETE", "/api/students/" + id, null).statusCode());
        }
    }

    private HttpResponse<String> send(String method, String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .method(method, json == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
