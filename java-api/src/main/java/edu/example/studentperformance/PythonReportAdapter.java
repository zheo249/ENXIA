package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.Map;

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
 *   Las secciones de los decoradores (statistics, predictions, performance_summary)
 *  ya vienen con los nombres de Python y se copian tal cual.
 */
public class PythonReportAdapter implements ReportGenerator {
    private final ReportClient client;
    private final Gson gson = new Gson();

    public PythonReportAdapter(ReportClient client) {
        this.client = client;
    }

    @Override
    public String generate(AcademicReport report, Student student)
            throws IOException, InterruptedException {
        return client.requestReport(report.getFormat(), toPythonFormat(report, student));
    }

    // Informe basico + secciones añadidas por los decoradores.
    JsonObject toPythonFormat(AcademicReport report, Student student) {
        JsonObject data = toPythonFormat(student);
        for (Map.Entry<String, Object> section : report.getAdditionalSections(student).entrySet()) {
            data.add(section.getKey(), gson.toJsonTree(section.getValue()));
        }
        return data;
    }

    // Convierte el estudiante de Java en el JSON que espera Python (informe basico).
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
                // Si no hay nota no se envia "score" y Python lo toma como sin nota.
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
