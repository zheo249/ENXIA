/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
/**
 *
 * @author UX54060
 */
/**
 * Añade las predicciones de las matriculas del curso academico mas reciente,
 * usando el microservicio Python de predicciones con la estrategia por defecto.
 */
public class PredictionsReportDecorator extends ReportDecorator {
    private final GradePredictor predictor;
    private final IntFunction<LocalDate> courseStartDate;   // courseId -> fecha de inicio

    public PredictionsReportDecorator(AcademicReport wrapped,
                                      GradePredictor predictor,
                                      IntFunction<LocalDate> courseStartDate) {
        super(wrapped);
        this.predictor = predictor;
        this.courseStartDate = courseStartDate;
    }

    @Override
    public Map<String, Object> getAdditionalSections(Student student) {
        Map<String, Object> sections = super.getAdditionalSections(student);
        List<Map<String, Object>> predictions = new ArrayList<>();
        List<Enrollment> enrollments = student.getEnrollments();

        // Sin matriculas no se solicita ninguna prediccion.
        if (!enrollments.isEmpty()) {
            int latestCourseId = enrollments.stream()
                    .map(Enrollment::getCourseId)
                    .distinct()
                    .max(Comparator.comparing((Integer id) -> courseStartDate.apply(id)))
                    .orElseThrow();

            for (Enrollment enrollment : enrollments) {
                if (enrollment.getCourseId() != latestCourseId) {
                    continue;
                }
                try {
                    double predicted = predictor.requestPrediction(
                            enrollment.getStudyHours(), enrollment.getDifficulty());

                    Map<String, Object> prediction = new LinkedHashMap<>();
                    prediction.put("subject", enrollment.getSubjectName());
                    prediction.put("academic_year", enrollment.getCourseName());
                    prediction.put("predicted_grade", predicted);
                    predictions.add(prediction);
                } catch (IOException exception) {
                    throw new ReportGenerationException("Prediction service is unavailable", exception);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new ReportGenerationException("Prediction was interrupted", exception);
                }
            }
        }

        sections.put("predictions", predictions);
        return sections;
    }
}
