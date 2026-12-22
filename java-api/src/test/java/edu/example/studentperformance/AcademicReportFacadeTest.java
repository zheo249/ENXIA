
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicReportFacadeTest {

    @Test
    void reportFacadeGeneratesReportForExistingStudent() throws Exception {
        // Arrange
        StudentRepository repository = mock(StudentRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);

        AcademicReportFacade facade =
                new AcademicReportFacade(repository, generator);

        int studentId = 1;
        Student student = new Student(studentId, "Ana", 10.0);

        when(repository.findById(studentId)).thenReturn(student);
        when(generator.generate(any(AcademicReport.class), same(student)))
                .thenReturn("Informe generado");

        // Act
        GeneratedReport result = facade.generateReport(studentId, "csv");

        // Assert
        assertNotNull(result);
        assertEquals("Informe generado", result.getContent());
        assertEquals(
                new CsvReport(studentId).getContentType(),
                result.getContentType()
        );
        assertEquals(
                new CsvReport(studentId).getFileName(),
                result.getFileName()
        );
        verify(repository).findById(studentId);
        verify(generator).generate(any(AcademicReport.class), same(student));
    }
    

    @Test
    void reportFacadeRejectsNonExistingStudent() throws Exception {
        // Arrange
        StudentRepository repository = mock(StudentRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);

        AcademicReportFacade facade =
                new AcademicReportFacade(repository, generator);

        int studentId = 99;

        when(repository.findById(studentId)).thenReturn(null);

        // Act
        // Assert
        assertThrows(
                NotFoundException.class,
                () -> facade.generateReport(studentId, "csv")
        );

        verify(repository).findById(studentId);
        verifyNoInteractions(generator);
    }

    @Test
    void reportFacadeHandlesReportClientFailure() throws Exception {
        // Arrange
        StudentRepository repository = mock(StudentRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);

        AcademicReportFacade facade =
                new AcademicReportFacade(repository, generator);

        int studentId = 1;
        Student student = new Student(studentId, "Ana", 10.0);

        when(repository.findById(studentId)).thenReturn(student);
        when(generator.generate(any(AcademicReport.class), same(student)))
                .thenThrow(new IOException("Error de conexión"));

        // Act
        // Assert
        ReportGenerationException exception = assertThrows(
                ReportGenerationException.class,
                () -> facade.generateReport(studentId, "csv")
        );

        assertInstanceOf(IOException.class, exception.getCause());

        verify(repository).findById(studentId);
        verify(generator).generate(any(AcademicReport.class), same(student));
    }
}
