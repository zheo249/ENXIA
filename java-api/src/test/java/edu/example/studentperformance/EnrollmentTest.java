/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnrollmentTest {

    @Test
    void enrollmentCanBeCreatedWithValidData() {
        Enrollment enrollment = new Enrollment(1, 10, "2026-2027",
                "IS", "MEDIUM", 12.0, 7.5);
        assertNotNull(enrollment);
        assertEquals(7.5, enrollment.getGrade());
    }

    @Test
    void enrollmentAcceptsZeroStudyHours() {
        Enrollment enrollment = new Enrollment(1, "IS", "MEDIUM", 0.0);
        assertEquals(0.0, enrollment.getStudyHours());
    }

    @Test
    void enrollmentRejectsNegativeStudyHours() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrollment(1, "IS", "MEDIUM", -1.0));
    }

    @Test
    void enrollmentCanBeCreatedWithoutGrade() {
        Enrollment enrollment = new Enrollment(1, 10, "2026-2027",
                "IS", "MEDIUM", 5.0, null);
        assertNull(enrollment.getGrade());
    }

    @Test
    void enrollmentAcceptsZeroGrade() {
        Enrollment enrollment = new Enrollment(1, 10, "2026-2027",
                "IS", "MEDIUM", 5.0, 0.0);
        assertEquals(0.0, enrollment.getGrade());
    }

    @Test
    void enrollmentAcceptsMaximumGrade() {
        Enrollment enrollment = new Enrollment(1, 10, "2026-2027",
                "IS", "MEDIUM", 5.0, 10.0);
        assertEquals(10.0, enrollment.getGrade());
    }

    @Test
    void enrollmentRejectsNegativeGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrollment(1, 10, "2026-2027",
                        "IS", "MEDIUM", 5.0, -0.1));
    }

    @Test
    void enrollmentRejectsGradeAboveTen() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrollment(1, 10, "2026-2027",
                        "IS", "MEDIUM", 5.0, 10.1));
    }
}