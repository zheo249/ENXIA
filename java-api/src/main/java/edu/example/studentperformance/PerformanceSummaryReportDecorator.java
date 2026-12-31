/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/**
 *
 * @author UX54060
 */
public class PerformanceSummaryReportDecorator extends ReportDecorator {

    public PerformanceSummaryReportDecorator(AcademicReport wrapped) {
        super(wrapped);
    }

    @Override
    public Map<String, Object> getAdditionalSections(Student student) {
        Map<String, Object> sections = super.getAdditionalSections(student);
        List<Enrollment> enrollments = student.getEnrollments();

        Optional<Enrollment> best = enrollments.stream()
                .filter(e -> e.getGrade() != null)
                .max(Comparator.comparingDouble(Enrollment::getGrade));
        Optional<Enrollment> worst = enrollments.stream()
                .filter(e -> e.getGrade() != null)
                .min(Comparator.comparingDouble(Enrollment::getGrade));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("highest_grade_subject",
                best.map(Enrollment::getSubjectName).orElse(StatisticsReportDecorator.NOT_AVAILABLE));
        summary.put("highest_grade", best.map(Enrollment::getGrade).orElse(null));
        summary.put("lowest_grade_subject",
                worst.map(Enrollment::getSubjectName).orElse(StatisticsReportDecorator.NOT_AVAILABLE));
        summary.put("lowest_grade", worst.map(Enrollment::getGrade).orElse(null));
        summary.put("distinct_academic_courses",
                enrollments.stream().map(Enrollment::getCourseId).distinct().count());

        sections.put("performance_summary", summary);
        return sections;
    }
}
