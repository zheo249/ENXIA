package edu.example.studentperformance;

import java.io.IOException;

/**
 * Lo que necesita la aplicación para generar informes (HU-05).
 * El resto del backend solo conoce esta interfaz, no sabe que detrás hay un
 * microservicio Python.
 */
public interface ReportGenerator {

    String generate(AcademicReport report, Student student)
            throws IOException, InterruptedException;
}
