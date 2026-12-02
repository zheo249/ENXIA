package edu.example.studentperformance;

/**
 * Resultado de generar un informe: el contenido ya generado por el microservicio
 * Python junto con lo necesario para devolverlo como descarga HTTP.
 */
public class GeneratedReport {
    private final String content;
    private final String contentType;
    private final String fileName;

    public GeneratedReport(String content, String contentType, String fileName) {
        this.content = content;
        this.contentType = contentType;
        this.fileName = fileName;
    }

    public String getContent() {
        return content;
    }

    public String getContentType() {
        return contentType;
    }

    public String getFileName() {
        return fileName;
    }
}
