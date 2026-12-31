package edu.example.studentperformance.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SubjectIntegrationTest {

    private static final String API_URL = envOrDefault("JAVA_API_URL", "http://localhost:8080");
    private static HttpClient client;

    private final List<Integer> createdSubjectIds = new ArrayList<>();
    private final List<Integer> createdStudentIds = new ArrayList<>();
    private final List<Integer> createdCourseIds = new ArrayList<>();

    @BeforeAll
    static void initClient() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @AfterEach
    void cleanup() {
        for (int studentId : reversed(createdStudentIds)) {
            deleteQuietly("/api/students/" + studentId);
        }
        for (int subjectId : reversed(createdSubjectIds)) {
            deleteQuietly("/api/subjects/" + subjectId);
        }
        for (int courseId : reversed(createdCourseIds)) {
            deleteQuietly("/api/courses/" + courseId);
        }
        createdStudentIds.clear();
        createdSubjectIds.clear();
        createdCourseIds.clear();
    }

    @Test
    void createdSubjectIsTrimmedAndListed() throws Exception {
        String baseName = "Calc-" + shortTag();
        JsonObject body = new JsonObject();
        body.addProperty("name", "   " + baseName + "   ");
        body.addProperty("difficulty", "HARD");

        HttpResponse<String> postRes = postJson("/api/subjects", body.toString());
        assertEquals(201, postRes.statusCode());

        JsonObject created = JsonParser.parseString(postRes.body()).getAsJsonObject();
        int id = created.get("id").getAsInt();
        createdSubjectIds.add(id);
        assertEquals(baseName, created.get("name").getAsString());

        HttpResponse<String> listRes = get("/api/subjects");
        assertEquals(200, listRes.statusCode());
        JsonArray list = JsonParser.parseString(listRes.body()).getAsJsonArray();
        assertNotNull(findById(list, id));
    }

    @Test
    void duplicateSubjectNameReturnsConflict() throws Exception {
        String name = "Fis-" + shortTag();
        int id = createSubject(name, "MEDIUM");
        createdSubjectIds.add(id);

        JsonObject dup = new JsonObject();
        dup.addProperty("name", "  " + name.toLowerCase() + "  ");
        dup.addProperty("difficulty", "EASY");

        HttpResponse<String> res = postJson("/api/subjects", dup.toString());
        assertEquals(409, res.statusCode());
    }

    @Test
    void getUpdateAndDeleteSubjectById() throws Exception {
        String original = "Quim-" + shortTag();
        String updated = "Quim2-" + shortTag();
        int id = createSubject(original, "EASY");
        createdSubjectIds.add(id);

        HttpResponse<String> getRes = get("/api/subjects/" + id);
        assertEquals(200, getRes.statusCode());

        JsonObject putBody = new JsonObject();
        putBody.addProperty("name", updated);
        putBody.addProperty("difficulty", "HARD");
        HttpResponse<String> putRes = putJson("/api/subjects/" + id, putBody.toString());
        assertEquals(200, putRes.statusCode());
        assertEquals(updated, JsonParser.parseString(putRes.body()).getAsJsonObject().get("name").getAsString());

        HttpResponse<String> delRes = delete("/api/subjects/" + id);
        assertEquals(204, delRes.statusCode());
        createdSubjectIds.remove(Integer.valueOf(id));

        assertEquals(404, get("/api/subjects/" + id).statusCode());
    }

    @Test
    void deletingSubjectWithEnrollmentReturnsConflict() throws Exception {
        int subjectId = createSubject("Prog-" + shortTag(), "HARD");
        createdSubjectIds.add(subjectId);

        int courseId = createCourse("C-" + shortTag(), "2026-09-01", "2027-06-30");
        createdCourseIds.add(courseId);

        int studentId = createStudent("Alumno-" + shortTag());
        createdStudentIds.add(studentId);

        JsonObject enrollment = new JsonObject();
        enrollment.addProperty("subjectId", subjectId);
        enrollment.addProperty("courseId", courseId);
        enrollment.addProperty("studyHours", 5.0);
        enrollment.addProperty("grade", 6.0);
        assertEquals(201, postJson("/api/students/" + studentId + "/enrollments", enrollment.toString()).statusCode());

        HttpResponse<String> delConflict = delete("/api/subjects/" + subjectId);
        assertEquals(409, delConflict.statusCode());
        assertTrue(get("/api/subjects/" + subjectId).statusCode() == 200);
    }

    @Test
    void invalidDifficultyReturnsBadRequest() throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("name", "Err-" + shortTag());
        body.addProperty("difficulty", "IMPOSSIBLE");

        HttpResponse<String> res = postJson("/api/subjects", body.toString());
        assertEquals(400, res.statusCode());
    }

    // --- Helpers ---

    private int createSubject(String name, String difficulty) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.addProperty("difficulty", difficulty);
        HttpResponse<String> res = postJson("/api/subjects", body.toString());
        assertEquals(201, res.statusCode());
        return JsonParser.parseString(res.body()).getAsJsonObject().get("id").getAsInt();
    }

    private int createStudent(String name) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.addProperty("studyHours", 0.0);
        HttpResponse<String> res = postJson("/api/students", body.toString());
        assertEquals(201, res.statusCode());
        return JsonParser.parseString(res.body()).getAsJsonObject().get("id").getAsInt();
    }

    private int createCourse(String name, String startDate, String endDate) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("name", name.substring(0, Math.min(name.length(), 20)));
        body.addProperty("startDate", startDate);
        body.addProperty("endDate", endDate);
        HttpResponse<String> res = postJson("/api/courses", body.toString());
        assertEquals(201, res.statusCode());
        return JsonParser.parseString(res.body()).getAsJsonObject().get("id").getAsInt();
    }

    private JsonObject findById(JsonArray array, int id) {
        for (JsonElement elem : array) {
            JsonObject obj = elem.getAsJsonObject();
            if (obj.has("id") && obj.get("id").getAsInt() == id) {
                return obj;
            }
        }
        return null;
    }

    private void deleteQuietly(String path) {
        try {
            delete(path);
        } catch (IOException | InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(
                HttpRequest.newBuilder(URI.create(API_URL + path)).timeout(Duration.ofSeconds(15)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postJson(String path, String json) throws IOException, InterruptedException {
        return client.send(
                HttpRequest.newBuilder(URI.create(API_URL + path))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> putJson(String path, String json) throws IOException, InterruptedException {
        return client.send(
                HttpRequest.newBuilder(URI.create(API_URL + path))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path) throws IOException, InterruptedException {
        return client.send(
                HttpRequest.newBuilder(URI.create(API_URL + path)).timeout(Duration.ofSeconds(15)).DELETE().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static String shortTag() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private static <T> List<T> reversed(List<T> list) {
        List<T> copy = new ArrayList<>(list);
        Collections.reverse(copy);
        return copy;
    }
}