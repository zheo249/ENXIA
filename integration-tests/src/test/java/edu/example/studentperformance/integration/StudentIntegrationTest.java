/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentIntegrationTest {

    private static final String BASE = env("JAVA_API_URL", "http://localhost:8080");

    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    // IDs creados por cada prueba, para limpiarlos al terminar
    private final List<Integer> students = new ArrayList<>();
    private final List<Integer> subjects = new ArrayList<>();
    private final List<Integer> courses = new ArrayList<>();

    @Test
    void createdStudentAppearsInList() throws Exception {                 // 001
        String name = unique("Ana");
        JsonObject student = createStudent("   " + name + "   ");
        int id = student.get("id").getAsInt();
        assertEquals(name, student.get("name").getAsString());

        boolean found = false;
        for (JsonElement element : get("/api/students").getAsJsonArray()) {
            JsonObject item = element.getAsJsonObject();
            if (item.get("id").getAsInt() == id) {
                assertEquals(name, item.get("name").getAsString());
                found = true;
            }
        }
        assertTrue(found, "El estudiante creado no aparece en la lista");
    }

    @Test
    void sameNameKeepsSeparateIdentities() throws Exception {             // 002
        String name = unique("Ana");
        int first = createStudent(name).get("id").getAsInt();
        int second = createStudent(name).get("id").getAsInt();

        assertTrue(first != second);
        for (int id : new int[]{first, second}) {
            JsonObject student = get("/api/students/" + id).getAsJsonObject();
            assertEquals(id, student.get("id").getAsInt());
            assertEquals(name, student.get("name").getAsString());
        }
    }

    @Test
    void renamePreservesEnrollmentHistory() throws Exception {            // 003
        int id = createStudent(unique("Ana")).get("id").getAsInt();
        enroll(id);
        JsonArray before = get("/api/students/" + id + "/enrollments").getAsJsonArray();
        assertEquals(1, before.size());

        String newName = unique("Eva");
        JsonObject body = new JsonObject();
        body.addProperty("name", newName);
        expect(200, send("PUT", "/api/students/" + id, body.toString()));

        assertEquals(newName, get("/api/students/" + id).getAsJsonObject().get("name").getAsString());
        assertEquals(before, get("/api/students/" + id + "/enrollments").getAsJsonArray());
    }

    @Test
    void studentDeletionCascadesOnlyAcademicRows() throws Exception {     // 004
        int id = createStudent(unique("Ana")).get("id").getAsInt();
        enroll(id);
        int notifications = count("academic_notifications", id);
        int activity = count("academic_activity_log", id);
        assertTrue(notifications > 0 && activity > 0);

        expect(204, send("DELETE", "/api/students/" + id, null));

        expect(404, send("GET", "/api/students/" + id, null));
        assertEquals(0, get("/api/students/" + id + "/enrollments").getAsJsonArray().size());
        assertTrue(contains("/api/subjects", subjects.get(0)));
        assertTrue(contains("/api/courses", courses.get(0)));
        assertEquals(notifications, count("academic_notifications", id));
        assertEquals(activity, count("academic_activity_log", id));
    }

    @AfterEach
    void cleanUp() throws Exception {
        for (int id : students) {
            send("DELETE", "/api/students/" + id, null);   // en 004 ya está borrado
            sql("DELETE FROM academic_notifications WHERE student_id = ?", id);
            sql("DELETE FROM academic_activity_log WHERE student_id = ?", id);
        }
        for (int id : courses) {
            expect(204, send("DELETE", "/api/courses/" + id, null));
        }
        for (int id : subjects) {
            sql("DELETE FROM subjects WHERE id = ?", id);  // aún no hay DELETE en la API
        }
    }

    // ---------- Preparación de datos ----------

    private JsonObject createStudent(String name) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        JsonObject created = post("/api/students", body);
        students.add(created.get("id").getAsInt());
        return created;
    }

    private void enroll(int studentId) throws Exception {
        JsonObject subject = new JsonObject();
        subject.addProperty("name", unique("Sub"));
        subject.addProperty("difficulty", "HARD");
        int subjectId = post("/api/subjects", subject).get("id").getAsInt();
        subjects.add(subjectId);

        JsonObject course = new JsonObject();
        course.addProperty("name", unique("C"));
        course.addProperty("startDate", "2026-09-01");
        course.addProperty("endDate", "2027-07-31");
        int courseId = post("/api/courses", course).get("id").getAsInt();
        courses.add(courseId);

        JsonObject enrollment = new JsonObject();
        enrollment.addProperty("subjectId", subjectId);
        enrollment.addProperty("courseId", courseId);
        enrollment.addProperty("studyHours", 20);
        enrollment.addProperty("grade", 7);
        expect(201, send("POST", "/api/students/" + studentId + "/enrollments", enrollment.toString()));
    }

    // ---------- HTTP ----------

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

    private static void expect(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(),
                response.request().method() + " " + response.uri() + " " + response.body());
    }

    private JsonElement get(String path) throws Exception {
        HttpResponse<String> response = send("GET", path, null);
        expect(200, response);
        return JsonParser.parseString(response.body());
    }

    private JsonObject post(String path, JsonObject body) throws Exception {
        HttpResponse<String> response = send("POST", path, body.toString());
        expect(201, response);
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private boolean contains(String path, int id) throws Exception {
        for (JsonElement element : get(path).getAsJsonArray()) {
            if (element.getAsJsonObject().get("id").getAsInt() == id) return true;
        }
        return false;
    }

    // ---------- MySQL ----------

    private static Connection connect() throws SQLException {
        String url = "jdbc:mysql://" + env("DB_HOST", "mysql") + ":" + env("DB_PORT", "3306")
                + "/" + env("DB_NAME", "predictor") + "?useSSL=false&allowPublicKeyRetrieval=true";
        return DriverManager.getConnection(url, env("DB_USER", "app"), env("DB_PASSWORD", "app"));
    }

    private static int count(String table, int studentId) throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM " + table + " WHERE student_id = ?")) {
            p.setInt(1, studentId);
            ResultSet r = p.executeQuery();
            r.next();
            return r.getInt(1);
        }
    }

    private static void sql(String statement, int id) throws SQLException {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(statement)) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    private static String env(String name, String fallback) {
        return System.getenv().getOrDefault(name, fallback);
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
