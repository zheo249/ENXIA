package edu.example.studentperformance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock private StudentRepository repository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private PredictionClient predictionClient;
    @Mock private AcademicEventManager eventManager;

    @InjectMocks private StudentService service;

    @Test
    void studentServiceReturnsAllStudents() {
        // Arrange
        List<Student> expected = List.of(
                new Student(1, "Ana", 10), new Student(2, "Brais", 5));
        when(repository.findAll()).thenReturn(expected);

        // Act
        List<Student> students = service.getAllStudents();

        // Assert
        assertEquals(expected, students);
        verify(repository).findAll();
    }

    @Test
    void studentServiceReturnsEmptyStudentList() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        List<Student> students = service.getAllStudents();

        // Assert
        assertNotNull(students);
        assertTrue(students.isEmpty());
        verify(repository).findAll();
    }

    @Test
    void studentServiceFindsExistingStudent() {
        // Arrange
        Student expected = new Student(1, "Ana", 10);
        when(repository.findById(1)).thenReturn(expected);

        // Act
        Student student = service.getStudent(1);

        // Assert
        assertSame(expected, student);
        verify(repository).findById(1);
    }

    @Test
    void studentServiceHandlesNonExistingStudent() {
        // Arrange
        when(repository.findById(99)).thenReturn(null);

        // Act
        Student student = service.getStudent(99);

        // Assert
        assertNull(student);
        verify(repository).findById(99);
    }

    @Test
    void studentServiceRejectsNullStudentWithoutSaving() {
        // Arrange
        Student student = null;

        // Act
        Student created = service.createStudent(student);

        // Assert
        assertNull(created);
        verifyNoInteractions(repository, eventManager);
    }
}
