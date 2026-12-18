package edu.example.studentperformance;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Las predicciones las coordina StudentService. */
@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {

    @Mock private StudentRepository repository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private PredictionClient predictionClient;
    @Mock private AcademicEventManager eventManager;

    @InjectMocks private StudentService service;

    @Test
    void predictionClientReceivesCorrectStudyHours() throws IOException, InterruptedException {
        // Arrange
        givenStudentWithTwoEnrollments();
        givenExistingSecondSubject();
        givenSuccessfulPrediction();

        // Act
        service.predictAllSubjects(1, "difficulty");

        // Assert
        verify(predictionClient).requestPrediction(eq(12.5), anyString(), anyString(), anyList());
        verify(predictionClient).requestPrediction(eq(40.0), anyString(), anyString(), anyList());
    }

    @Test
    void predictionClientReceivesCorrectDifficulty() throws IOException, InterruptedException {
        // Arrange
        givenStudentWithTwoEnrollments();
        givenExistingSecondSubject();
        givenSuccessfulPrediction();

        // Act
        service.predictAllSubjects(1, "difficulty");

        // Assert: cada dificultad va con las horas de su matrícula
        verify(predictionClient).requestPrediction(eq(12.5), eq("EASY"), anyString(), anyList());
        verify(predictionClient).requestPrediction(eq(40.0), eq("HARD"), anyString(), anyList());
    }

    @Test
    void predictionClientReceivesSelectedStrategy() throws IOException, InterruptedException {
        // Arrange
        givenStudentWithTwoEnrollments();
        givenSuccessfulPrediction();

        // Act
        service.predictGrade(1, "history");

        // Assert
        verify(predictionClient).requestPrediction(anyDouble(), anyString(), eq("history"), anyList());
    }

    @Test
    void predictionServiceHandlesClientFailure() throws IOException, InterruptedException {
        // Arrange
        givenStudentWithTwoEnrollments();
        IOException failure = new IOException("Servicio de predicción no disponible");
        when(predictionClient.requestPrediction(anyDouble(), any(), any(), any()))
                .thenThrow(failure);

        // Act
        IOException thrown = assertThrows(IOException.class,
                () -> service.predictGrade(1, "difficulty"));

        // Assert
        assertSame(failure, thrown);
        verify(predictionClient).requestPrediction(anyDouble(), any(), any(), any());
    }

    private void givenStudentWithTwoEnrollments() {
        Student student = new Student(1, "Ana", 52.5);
        student.setEnrollments(new ArrayList<>(List.of(
                new Enrollment(10, 100, "2026/2027", "Álgebra", "EASY", 12.5, null),
                new Enrollment(20, 100, "2026/2027", "Física", "HARD", 40, null))));
        when(repository.findById(1)).thenReturn(student);
        doReturn(new Subject(10, "Álgebra", "EASY")).when(subjectRepository).findById(10);
    }

    private void givenExistingSecondSubject() {
        doReturn(new Subject(20, "Física", "HARD")).when(subjectRepository).findById(20);
    }

    private void givenSuccessfulPrediction() throws IOException, InterruptedException {
        when(predictionClient.requestPrediction(anyDouble(), any(), any(), any()))
                .thenReturn(new PredictionResult(7.0, "difficulty"));
    }
}
