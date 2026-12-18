/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CourseTest {

    @Test
    void courseCanBeCreatedWithValidData() {
        Course course = new Course(1, "2026-2027", "2026-09-01", "2027-06-30");
        assertNotNull(course);
        assertEquals("2026-2027", course.getName());
    }

    @Test
    void courseCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, null, "2026-09-01", "2027-06-30"));
    }

    @Test
    void courseCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, "", "2026-09-01", "2027-06-30"));
    }

    @Test
    void courseCannotBeCreatedWithNullStartDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, "2026-2027", null, "2027-06-30"));
    }

    @Test
    void courseCannotBeCreatedWithNullEndDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, "2026-2027", "2026-09-01", null));
    }

    @Test
    void courseEndDateCannotBeBeforeStartDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, "2026-2027", "2026-09-01", "2026-08-01"));
    }

    @Test
    void courseEndDateCannotEqualStartDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Course(1, "2026-2027", "2026-09-01", "2026-09-01"));
    }
}
