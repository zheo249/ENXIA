
package edu.example.studentperformance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportFactoryTest {

    @Test
    void reportFactoryCreatesCsvReport() {
        // Arrange
        String format = "csv";
        int studentId = 1;

        // Act
        AcademicReport report = ReportFactory.create(format, studentId);

        // Assert
        assertInstanceOf(CsvReport.class, report);
    }

    @Test
    void reportFactoryCreatesJsonReport() {
        // Arrange
        String format = "json";
        int studentId = 1;

        // Act
        AcademicReport report = ReportFactory.create(format, studentId);

        // Assert
        assertInstanceOf(JsonReport.class, report);
    }

    @Test
    void reportFactoryRejectsNullFormat() {
        // Arrange
        String format = null;
        int studentId = 1;

        // Act y Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ReportFactory.create(format, studentId);
        });
    }

    @Test
    void reportFactoryRejectsUnsupportedFormat() {
        // Arrange
        String format = "pdf";
        int studentId = 1;

        // Act y Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ReportFactory.create(format, studentId);
        });
    }
}
