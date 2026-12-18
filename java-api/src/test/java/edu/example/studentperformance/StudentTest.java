package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StudentTest {

    @Test
    void studentCanBeCreatedWithValidData() {
        int id = 1;
        String name = "Ana";
        double studyHours = 0;

        Student student = new Student(id, name, studyHours);

        assertNotNull(student);
        assertEquals(id, student.getId());
        assertEquals(name, student.getName());
    }

    @Test
    void studentCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student(1, null, 2.0));
    }

    @Test
    void studentCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student(1, "", 2.0));
    }

    @Test
    void studentCannotBeCreatedWithBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student(1, "   ", 2.0));
    }

    @Test
    void studentNameCanBeUpdated() {
        Student student = new Student(1, "Ana", 2.0);
        student.setName("Ana María");
        assertEquals("Ana María", student.getName());
    }

    @Test
    void studentNameCannotBeUpdatedToNull() {
        Student student = new Student(1, "Ana", 2.0);
        assertThrows(IllegalArgumentException.class, () -> student.setName(null));
    }

    @Test
    void studentNameCannotBeUpdatedToEmpty() {
        Student student = new Student(1, "Ana", 2.0);
        assertThrows(IllegalArgumentException.class, () -> student.setName(""));
    }
}
