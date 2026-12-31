/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
/**
 *
 * @author UX54060
 */
public class ObserverTest {
    
    private final AcademicEventManager manager = new AcademicEventManager();
    private final AcademicEvent event = mock(AcademicEvent.class);
    
    //El observador registrado recibe el evento. 
    @Test
    void eventPublisherNotifiesRegisteredObserver(){
    
      AcademicEventObserver observer = mock(AcademicEventObserver.class);
      manager.addObserver(observer);
      
      manager.notifyObservers(event);
      
      verify(observer).update(event);
    
    }
    
    //Todos los observadores registrados reciben el evento. 
    @Test
    void eventPublisherNotifiesAllRegisteredObservers(){
    
        AcademicEventObserver first = mock(AcademicEventObserver.class);
        AcademicEventObserver second = mock(AcademicEventObserver.class);
        
        manager.addObserver(first);
        manager.addObserver(second);
        
        manager.notifyObservers(event);
        
        verify(first).update(event);
        verify(second).update(event);
    
    }
    
    //Publicar sin observadores no produce errores.
    @Test
    void eventPublisherWorksWithoutObservers() {          
        assertDoesNotThrow(() -> manager.notifyObservers(event));
    }
    
    //ESTO LO HE VIBECODEADO, SON COSAS DE CLASES "WHEN,THEN..." 
        // Crea el servicio con dependencias simuladas y un publicador real
    private void enroll(Double grade, boolean studentExists, AcademicEventObserver observer) {
        StudentRepository students = mock(StudentRepository.class);
        SubjectRepository subjects = mock(SubjectRepository.class);
        CourseRepository courses = mock(CourseRepository.class);
        Student student = mock(Student.class);
        Enrollment enrollment = mock(Enrollment.class);

        when(enrollment.getSubjectId()).thenReturn(2);
        when(enrollment.getCourseId()).thenReturn(1);
        when(enrollment.getStudyHours()).thenReturn(5.0);
        when(enrollment.getGrade()).thenReturn(grade);
        when(subjects.findById(2)).thenReturn(mock(Subject.class));
        when(courses.findById(1)).thenReturn(mock(Course.class));
        if (studentExists) {
            when(student.getEnrollments()).thenReturn(new ArrayList<>());
            when(students.findById(7)).thenReturn(student);
            when(students.update(7, student)).thenReturn(student);
        }

        manager.addObserver(observer);
        new EnrollmentService(students, subjects, courses, manager).createEnrollment(7, enrollment);
    }
    
    
        private Student studentWithGrade(double grade) {
        Enrollment enrollment = mock(Enrollment.class);
        when(enrollment.getSubjectId()).thenReturn(2);
        when(enrollment.getCourseId()).thenReturn(1);
        when(enrollment.getGrade()).thenReturn(grade);

        Student student = mock(Student.class);
        when(student.getId()).thenReturn(7);
        when(student.getName()).thenReturn("Ana");
        when(student.getEnrollments()).thenReturn(List.of(enrollment));
        return student;
    }

    // Cambia la nota de 4 a 8; saveOk indica si el guardado funciona
    private void updateGrade(boolean saveOk, AcademicEventObserver observer) {
        StudentRepository students = mock(StudentRepository.class);
        SubjectRepository subjects = mock(SubjectRepository.class);
        CourseRepository courses = mock(CourseRepository.class);
        Student before = studentWithGrade(4.0);
        Student after = studentWithGrade(8.0);

        when(students.findById(7)).thenReturn(before);
        when(students.update(7, after)).thenReturn(saveOk ? after : null);
        when(subjects.findById(2)).thenReturn(mock(Subject.class));
        when(courses.findById(1)).thenReturn(mock(Course.class));

        manager.addObserver(observer);
        new StudentService(students, subjects, courses, mock(PredictionClient.class), manager)
                .updateStudent(7, after);
    }
    
    //Registrar una matrícula genera el evento correspondiente.  
    @Test
    void enrollmentCreationPublishesAcademicEvent() {     
        AcademicEventObserver observer = mock(AcademicEventObserver.class);
        enroll(null, true, observer);

        ArgumentCaptor<AcademicEvent> captor = ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer).update(captor.capture());
        assertEquals(AcademicEvent.EventType.NEW_ENROLLMENT, captor.getValue().getType());
        assertEquals(7, captor.getValue().getStudentId());
    }
    
    //Registrar una calificación genera el evento correspondiente. 
    @Test
    void gradeCreationPublishesAcademicEvent() {           
        AcademicEventObserver observer = mock(AcademicEventObserver.class);
        enroll(8.0, true, observer);

        ArgumentCaptor<AcademicEvent> captor = ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer, times(2)).update(captor.capture());
        AcademicEvent gradeEvent = captor.getAllValues().get(1);
        assertEquals(AcademicEvent.EventType.NEW_GRADE, gradeEvent.getType());
        assertEquals(7, gradeEvent.getStudentId());
    }
    
    //Modificar una calificación genera el evento correspondiente. 
    @Test
    void gradeUpdatePublishesAcademicEvent() {              // 092
        AcademicEventObserver observer = mock(AcademicEventObserver.class);
        updateGrade(true, observer);

        ArgumentCaptor<AcademicEvent> captor = ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer).update(captor.capture());
        assertEquals(AcademicEvent.EventType.GRADE_UPDATED, captor.getValue().getType());
        assertEquals(7, captor.getValue().getStudentId());
    }
    
    //Una matrícula fallida no genera eventos. 
    @Test
    void failedEnrollmentDoesNotPublishAcademicEvent() {   
        AcademicEventObserver observer = mock(AcademicEventObserver.class);

        assertThrows(NotFoundException.class, () -> enroll(null, false, observer));

        verifyNoInteractions(observer);
    }
    
    //Una modificación fallida de nota no genera eventos.
    @Test
    void failedGradeUpdateDoesNotPublishAcademicEvent() {   // 094
        AcademicEventObserver observer = mock(AcademicEventObserver.class);
        updateGrade(false, observer);

        verifyNoInteractions(observer);
    }
}
