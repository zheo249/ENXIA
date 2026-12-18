package edu.example.studentperformance;

import java.io.IOException;
import java.time.LocalDate;
/**
 * Fachada (patron Facade) para generar informes academicos (HU-06).
 * Coordina la factoria, el repositorio, los decoradores (HU-04) y el adaptador
 * del microservicio Python.
 */
public class AcademicReportFacade {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final GradePredictor gradePredictor;
    private final ReportGenerator reportGenerator;

    public AcademicReportFacade(StudentRepository studentRepository,
                                CourseRepository courseRepository,
                                GradePredictor gradePredictor,
                                ReportGenerator reportGenerator) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.gradePredictor = gradePredictor;
        this.reportGenerator = reportGenerator;
    }

    /** Informe basico, sin informacion adicional. */
    public GeneratedReport generateReport(int studentId, String format) {
        return generateReport(studentId, format, ReportOptions.none());
    }

    /**
     * Genera el informe academico de un estudiante con la informacion adicional elegida.
     *
     * @throws IllegalArgumentException   si el formato no existe o no se indica
     * @throws NotFoundException          si el estudiante no existe
     * @throws ReportGenerationException  si falla el servicio de informes o el de predicciones
     * @throws DataAccessException        si falla la base de datos
     */
    public GeneratedReport generateReport(int studentId, String format, ReportOptions options) {
        // 1. La factoria crea el informe base y rechaza formatos no admitidos.
        AcademicReport report = ReportFactory.create(format, studentId);

        // 2. El estudiante con todas sus matriculas.
        Student student = studentRepository.findById(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found");
        }

        // 3. Decoradores segun las opciones: se combinan sin clases por combinacion.
        if (options.statistics()) {
            report = new StatisticsReportDecorator(report);
        }
        if (options.predictions()) {
            report = new PredictionsReportDecorator(report, gradePredictor,
                    courseId -> LocalDate.parse(courseRepository.findById(courseId).getStartDate()));
        }
        if (options.summary()) {
            report = new PerformanceSummaryReportDecorator(report);
        }

        // 4. El adaptador traduce los datos al formato de Python y le pide el informe.
        try {
            String content = reportGenerator.generate(report, student);
            return new GeneratedReport(content, report.getContentType(), report.getFileName());
        } catch (IOException exception) {
            throw new ReportGenerationException("Report service is unavailable", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ReportGenerationException("Report generation was interrupted", exception);
        }
    }
}