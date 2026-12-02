package edu.example.studentperformance;

import java.io.IOException;

/**
 * Fachada (patron Facade) para generar informes academicos (HU-06).
 *
 * Generar un informe obliga a coordinar varias piezas: la factoria de informes,
 * el repositorio de estudiantes y el adaptador del microservicio Python. Esta
 * clase las esconde detras de una unica operacion, generateReport, de modo que
 * el controlador REST solo necesita conocer la fachada.
 */
public class AcademicReportFacade {
    private final StudentRepository studentRepository;
    private final ReportGenerator reportGenerator;

    public AcademicReportFacade(StudentRepository studentRepository, ReportGenerator reportGenerator) {
        this.studentRepository = studentRepository;
        this.reportGenerator = reportGenerator;
    }

    /**
     * Genera el informe academico de un estudiante.
     *
     * @param studentId identificador del estudiante
     * @param format    formato pedido ("csv" o "json")
     * @return contenido del informe y datos para su descarga
     * @throws IllegalArgumentException   si el formato no existe o no se indica
     * @throws NotFoundException          si el estudiante no existe
     * @throws ReportGenerationException  si falla el microservicio de informes
     * @throws DataAccessException        si falla la base de datos
     */
    public GeneratedReport generateReport(int studentId, String format) {
        // 1. La factoria crea el tipo de informe del formato pedido (y rechaza los
        //    no admitidos antes de consultar nada).
        AcademicReport report = ReportFactory.create(format, studentId);

        // 2. El estudiante con todas sus matriculas: cada una trae su asignatura,
        //    su curso academico, las horas de estudio y la nota historica.
        Student student = studentRepository.findById(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found");
        }

        // 3. El adaptador traduce los datos al formato de Python y le pide el informe.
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
