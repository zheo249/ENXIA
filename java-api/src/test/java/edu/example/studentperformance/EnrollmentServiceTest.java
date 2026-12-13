package edu.example.studentperformance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final int STUDENT_ID = 1;

    @Mock private StudentRepository studentRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private PredictionClient predictionClient;
    @Mock private AcademicEventManager eventManager;

    @InjectMocks private EnrollmentService service;

    @Test
    void enrollmentServiceCreatesValidEnrollment() {
        // Arrange
        Student student = student();
        Enrollment enrollment = enrollment(10, 100, null);
        givenExistingSubjectAndCourse(10, 100);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(student);
        when(studentRepository.update(STUDENT_ID, student)).thenReturn(student);

        // Act
        service.createEnrollment(STUDENT_ID, enrollment);

        // Assert
        assertEquals(List.of(enrollment), student.getEnrollments());
        verify(studentRepository).update(STUDENT_ID, student);
        AcademicEvent event = capturedEvent();
        assertEquals(AcademicEvent.EventType.NEW_ENROLLMENT, event.getType());
        assertEquals(STUDENT_ID, event.getStudentId());
    }

    @Test
    void enrollmentServiceRejectsNonExistingStudent() {
        // Arrange
        Enrollment enrollment = enrollment(10, 100, null);
        givenExistingSubjectAndCourse(10, 100);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(null);

        // Act and Assert
        assertThrows(NotFoundException.class,
                () -> service.createEnrollment(STUDENT_ID, enrollment));
        verify(studentRepository).findById(STUDENT_ID);
        verifyNothingSaved();
    }

    @Test
    void enrollmentServiceRejectsNonExistingSubject() {
        // Arrange
        Enrollment enrollment = enrollment(10, 100, null);
        when(subjectRepository.findById(10)).thenReturn(null);

        // Act and Assert
        assertThrows(NotFoundException.class,
                () -> service.createEnrollment(STUDENT_ID, enrollment));
        verify(subjectRepository).findById(10);
        verifyNothingSaved();
    }

    @Test
    void enrollmentServiceRejectsNonExistingCourse() {
        // Arrange
        Enrollment enrollment = enrollment(10, 100, null);
        when(subjectRepository.findById(10)).thenReturn(new Subject(10, "Álgebra", "MEDIUM"));
        when(courseRepository.findById(100)).thenReturn(null);

        // Act and Assert
        assertThrows(NotFoundException.class,
                () -> service.createEnrollment(STUDENT_ID, enrollment));
        verify(courseRepository).findById(100);
        verifyNothingSaved();
    }

    @Test
    void enrollmentServiceRejectsDuplicatedEnrollment() {
        // Arrange
        Student student = student(enrollment(10, 100, 6.0));
        Enrollment duplicated = enrollment(10, 100, null);
        givenExistingSubjectAndCourse(10, 100);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(student);

        // Act and Assert
        assertThrows(ConflictException.class,
                () -> service.createEnrollment(STUDENT_ID, duplicated));
        assertEquals(1, student.getEnrollments().size());
        verifyNothingSaved();
    }

    @Test
    void enrollmentServiceAllowsSameSubjectInDifferentCourse() {
        // Arrange
        Enrollment previous = enrollment(10, 100, 4.0);
        Enrollment repeated = enrollment(10, 101, null);
        Student student = student(previous);
        givenExistingSubjectAndCourse(10, 101);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(student);
        when(studentRepository.update(STUDENT_ID, student)).thenReturn(student);

        // Act
        service.createEnrollment(STUDENT_ID, repeated);

        // Assert
        assertEquals(List.of(previous, repeated), student.getEnrollments());
        verify(studentRepository).update(STUDENT_ID, student);
    }

    /*
     * Ejercita StudentService.updateStudent porque EnrollmentService solo consulta
     * y crea matrículas: en la aplicación, las notas se modifican actualizando
     * el estudiante completo.
     */
    @Test
    void enrollmentServiceUpdatesGradeWithoutChangingOtherEnrollments() {
        // Arrange
        StudentService studentService = new StudentService(studentRepository,
                subjectRepository, courseRepository, predictionClient, eventManager);
        Student previous = new Student(STUDENT_ID, "Ana", 65.5);
        previous.setEnrollments(new ArrayList<>(List.of(
                new Enrollment(10, 100, "Curso 100", "Álgebra", "EASY", 12.5, 5.0),
                new Enrollment(20, 100, "Curso 100", "Física", "HARD", 20.0, 6.0),
                new Enrollment(10, 101, "Curso 101", "Álgebra", "MEDIUM", 33.0, 7.5))));
        Student changes = copyStudent(previous);
        changes.getEnrollments().get(0).setGrade(9.0);

        givenExistingSubjectAndCourse(10, 101);
        givenExistingSubjectAndCourse(20, 100);
        when(studentRepository.findById(STUDENT_ID)).thenReturn(previous);
        when(studentRepository.update(STUDENT_ID, changes)).thenReturn(changes);

        // Act
        Student updated = studentService.updateStudent(STUDENT_ID, changes);

        // Assert
        assertSame(changes, updated);

        ArgumentCaptor<Student> saved = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).findById(STUDENT_ID);
        verify(studentRepository).update(eq(STUDENT_ID), saved.capture());
        List<Enrollment> enrollments = saved.getValue().getEnrollments();
        assertEquals(3, enrollments.size());
        assertEnrollment(enrollments.get(0), 10, 100, "Curso 100", "Álgebra",
                "EASY", 12.5, 9.0);
        assertEnrollment(enrollments.get(1), 20, 100, "Curso 100", "Física",
                "HARD", 20.0, 6.0);
        assertEnrollment(enrollments.get(2), 10, 101, "Curso 101", "Álgebra",
                "MEDIUM", 33.0, 7.5);

        AcademicEvent event = capturedEvent();
        assertEquals(AcademicEvent.EventType.GRADE_UPDATED, event.getType());
        assertEquals(STUDENT_ID, event.getStudentId());
        assertEquals(
                "Calificación modificada de 5.0 a 9.0. Asignatura: 10, curso: 100",
                event.getDescription());

        assertEnrollment(previous.getEnrollments().get(0), 10, 100, "Curso 100",
                "Álgebra", "EASY", 12.5, 5.0);
        assertEnrollment(previous.getEnrollments().get(1), 20, 100, "Curso 100",
                "Física", "HARD", 20.0, 6.0);
        assertEnrollment(previous.getEnrollments().get(2), 10, 101, "Curso 101",
                "Álgebra", "MEDIUM", 33.0, 7.5);
        verifyNoMoreInteractions(studentRepository, eventManager);
    }

    private void givenExistingSubjectAndCourse(int subjectId, int courseId) {
        doReturn(new Subject(subjectId, "Asignatura " + subjectId, "MEDIUM"))
                .when(subjectRepository).findById(subjectId);
        doReturn(new Course(courseId, "Curso " + courseId, "2026-09-01", "2027-06-30"))
                .when(courseRepository).findById(courseId);
    }

    private Student student(Enrollment... enrollments) {
        Student student = new Student(STUDENT_ID, "Ana", 30);
        student.setEnrollments(new ArrayList<>(List.of(enrollments)));
        return student;
    }

    private Enrollment enrollment(int subjectId, int courseId, Double grade) {
        return new Enrollment(subjectId, courseId, "Curso " + courseId,
                "Asignatura " + subjectId, "MEDIUM", 10, grade);
    }

    private Student copyStudent(Student student) {
        Student copy = new Student(student.getId(), student.getName(), student.getStudyHours());
        List<Enrollment> enrollments = new ArrayList<>();
        for (Enrollment enrollment : student.getEnrollments()) {
            enrollments.add(new Enrollment(
                    enrollment.getSubjectId(),
                    enrollment.getCourseId(),
                    enrollment.getCourseName(),
                    enrollment.getSubjectName(),
                    enrollment.getDifficulty(),
                    enrollment.getStudyHours(),
                    enrollment.getGrade()));
        }
        copy.setEnrollments(enrollments);
        return copy;
    }

    private void assertEnrollment(Enrollment enrollment, int subjectId, int courseId,
            String courseName, String subjectName, String difficulty,
            double studyHours, Double grade) {
        assertEquals(subjectId, enrollment.getSubjectId());
        assertEquals(courseId, enrollment.getCourseId());
        assertEquals(courseName, enrollment.getCourseName());
        assertEquals(subjectName, enrollment.getSubjectName());
        assertEquals(difficulty, enrollment.getDifficulty());
        assertEquals(studyHours, enrollment.getStudyHours());
        assertEquals(grade, enrollment.getGrade());
    }

    private AcademicEvent capturedEvent() {
        ArgumentCaptor<AcademicEvent> event = ArgumentCaptor.forClass(AcademicEvent.class);
        verify(eventManager).notifyObservers(event.capture());
        return event.getValue();
    }

    private void verifyNothingSaved() {
        verify(studentRepository, never()).update(any(), any());
        verifyNoInteractions(eventManager);
    }
}
