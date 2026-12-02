package edu.example.studentperformance;

/**
 * Fallo al generar un informe (por ejemplo, el microservicio Python de informes
 * no responde). El controlador la convierte en una respuesta HTTP 503.
 */
public class ReportGenerationException extends RuntimeException {
    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
