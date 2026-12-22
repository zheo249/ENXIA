
package edu.example.studentperformance;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PythonReportAdapterTest {

    @Test
    void reportAdapterTransformsStudentDataCorrectly() {
        // Arrange
        ReportClient client = mock(ReportClient.class);
        PythonReportAdapter adapter = new PythonReportAdapter(client);

        Student student = new Student(1, "Ana", 10.0);

        // Act
        JsonObject result = adapter.toPythonFormat(student);

        // Assert
        JsonObject studentData = result.getAsJsonObject("student");

        assertEquals(1, studentData.get("id").getAsInt());
        assertEquals("Ana", studentData.get("name").getAsString());
        assertTrue(result.getAsJsonArray("records").isEmpty());
    }

    @Test
    void reportAdapterTransformsEnrollmentsCorrectly() {
        // Arrange
        ReportClient client = mock(ReportClient.class);
        PythonReportAdapter adapter = new PythonReportAdapter(client);

        Student student = new Student(1, "Ana", 10.0);

        Enrollment enrollment1 = new Enrollment(
                1, 2025, "2025-2026",
                "Matematicas", "Dificil", 8.5, 9.0
        );

        Enrollment enrollment2 = new Enrollment(
                2, 2025, "2025-2026",
                "Programacion", "Media", 6.0, null
        );

        student.setEnrollments(List.of(enrollment1, enrollment2));

        // Act
        JsonObject result = adapter.toPythonFormat(student);
        JsonArray records = result.getAsJsonArray("records");

        // Assert
        assertEquals(2, records.size());

        JsonObject firstRecord = records.get(0).getAsJsonObject();

        assertEquals("Matematicas",
                firstRecord.get("name").getAsString());
        assertEquals("2025-2026",
                firstRecord.get("academic_year").getAsString());
        assertEquals(8.5,
                firstRecord.get("study_hours").getAsDouble());
        assertEquals(9.0,
                firstRecord.get("score").getAsDouble());

        JsonObject secondRecord = records.get(1).getAsJsonObject();

        assertEquals("Programacion",
                secondRecord.get("name").getAsString());
        assertEquals(6.0,
                secondRecord.get("study_hours").getAsDouble());

        assertFalse(secondRecord.has("score"));
    }

    @Test
    void reportAdapterCallsClientWithRequestedFormat() throws Exception {
        // Arrange
        ReportClient client = mock(ReportClient.class);
        PythonReportAdapter adapter = new PythonReportAdapter(client);

        Student student = new Student(1, "Ana", 10.0);
        AcademicReport report = new CsvReport(1);

        when(client.requestReport(eq("csv"), any(JsonObject.class)))
                .thenReturn("Informe generado");

        // Act
        String result = adapter.generate(report, student);

        // Assert
        assertEquals("Informe generado", result);

        verify(client).requestReport(eq("csv"), any(JsonObject.class));
    }
}
