package edu.example.studentperformance;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;

/**
 * Adaptador (patrón Adapter) entre Java y el microservicio Python de informes (HU-05).
 * Implementa ReportGenerator (lo que usa Java) y por dentro usa ReportClient (lo que
 * habla con Python). Su trabajo es traducir los nombres de los datos:
 *
 *   Java (Student / Enrollment)   ->  Python
 *   enrollments                   ->  records
 *   subjectName                   ->  name
 *   courseName                    ->  academic_year
 *   grade                         ->  score
 */
public class PythonReportAdapter implements ReportGenerator {
    private final ReportClient client;

    public PythonReportAdapter(ReportClient client) {
        this.client = client;
    }

    @Override
    public String generate(AcademicReport report, Student student)
            throws IOException, InterruptedException {
        return client.requestReport(report.getFormat(), toPythonFormat(student));
    }

    // Convierte el estudiante de Java en el JSON que espera Python.
    JsonObject toPythonFormat(Student student) {
        JsonObject pythonStudent = new JsonObject();
        pythonStudent.addProperty("id", student.getId());
        pythonStudent.addProperty("name", student.getName());

        JsonArray records = new JsonArray();
        if (student.getEnrollments() != null) {
            for (Enrollment enrollment : student.getEnrollments()) {
                JsonObject record = new JsonObject();
                record.addProperty("name", enrollment.getSubjectName());
                record.addProperty("academic_year", enrollment.getCourseName());
                record.addProperty("study_hours", enrollment.getStudyHours());
                // Si no hay nota no se envía "score" y Python lo toma como sin nota.
                if (enrollment.getGrade() != null) {
                    record.addProperty("score", enrollment.getGrade());
                }
                records.add(record);
            }
        }

        JsonObject data = new JsonObject();
        data.add("student", pythonStudent);
        data.add("records", records);
        return data;
    }
}
