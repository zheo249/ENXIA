/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.util.*;
/**
 *
 * @author UX54060
 */
/**
 * Añade estadisticas academicas. Solo cuentan las matriculas con nota;
 * la nota 5 se considera aprobada.
 */
public class StatisticsReportDecorator extends ReportDecorator {
    
    public static final String NOT_AVAILABLE = "N/A";
    private static final double PASS_GRADE = 5.0;

    public StatisticsReportDecorator(AcademicReport wrapped) {
        super(wrapped);
    }

    @Override
    public Map<String, Object> getAdditionalSections(Student student) {
        
        Map<String, Object> sections = super.getAdditionalSections(student);
        List<Enrollment> enrollments = student.getEnrollments();

        List<Double> grades = enrollments.stream()
                .map(Enrollment::getGrade)
                .filter(Objects::nonNull)
                .toList();

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("total_enrollments", enrollments.size());
        statistics.put("passed_subjects", grades.stream().filter(g -> g >= PASS_GRADE).count());
        statistics.put("failed_subjects", grades.stream().filter(g -> g < PASS_GRADE).count());
        statistics.put("average_grade", grades.isEmpty()
                ? NOT_AVAILABLE
                : grades.stream().mapToDouble(Double::doubleValue).average().getAsDouble());

        sections.put("statistics", statistics);
        return sections;
    }
}
