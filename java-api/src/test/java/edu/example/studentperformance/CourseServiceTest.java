package edu.example.studentperformance;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock private CourseRepository repository;

    @InjectMocks private CourseService service;

    @Test
    void courseServiceCreatesValidCourse() {
        // Arrange
        Course course = course(0);
        when(repository.existsByName("2026/2027", 0)).thenReturn(false);
        when(repository.create(course)).thenReturn(course);

        // Act
        Course created = service.createCourse(course);

        // Assert
        assertSame(course, created);
        verify(repository).create(course);
    }

    @Test
    void courseServiceRejectsDuplicatedCourse() {
        // Arrange
        Course course = course(0);
        when(repository.existsByName("2026/2027", 0)).thenReturn(true);

        // Act and Assert
        assertThrows(ConflictException.class, () -> service.createCourse(course));
        verify(repository).existsByName("2026/2027", 0);
        verify(repository, never()).create(any());
    }

    @Test
    void courseServiceDeletesCourseWithoutEnrollments() {
        // Arrange
        when(repository.findById(1)).thenReturn(course(1));
        when(repository.hasEnrollments(1)).thenReturn(false);

        // Act
        service.deleteCourse(1);

        // Assert
        verify(repository).hasEnrollments(1);
        verify(repository).delete(1);
    }

    @Test
    void courseServiceDoesNotDeleteCourseWithEnrollments() {
        // Arrange
        when(repository.findById(1)).thenReturn(course(1));
        when(repository.hasEnrollments(1)).thenReturn(true);

        // Act and Assert
        assertThrows(ConflictException.class, () -> service.deleteCourse(1));
        verify(repository).hasEnrollments(1);
        verify(repository, never()).delete(anyInt());
    }

    private Course course(int id) {
        return new Course(id, "2026/2027", "2026-09-01", "2027-06-30");
    }
}
