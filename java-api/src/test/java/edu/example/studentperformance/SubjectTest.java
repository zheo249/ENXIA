/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
/**
 *
 * @author UX54060
 */


public class SubjectTest {

    @Test
    void subjectCanBeCreatedWithValidData() {
        Subject subject = new Subject(1, "Matemáticas", "MEDIUM");
        assertNotNull(subject);
        assertEquals("Matemáticas", subject.getName());
        assertEquals("MEDIUM", subject.getDifficulty());
    }

    @Test
    void subjectCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Subject(1, null, "MEDIUM"));
    }

    @Test
    void subjectCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Subject(1, "", "MEDIUM"));
    }

    @Test
    void subjectCannotBeCreatedWithNullDifficulty() {
        assertThrows(IllegalArgumentException.class,
                () -> new Subject(1, "Matemáticas", null));
    }

    @Test
    void subjectAcceptsEasyDifficulty() {
        Subject subject = new Subject(1, "Programación", "EASY");
        assertEquals("EASY", subject.getDifficulty());
    }

    @Test
    void subjectAcceptsMediumDifficulty() {
        Subject subject = new Subject(1, "Bases de Datos", "MEDIUM");
        assertEquals("MEDIUM", subject.getDifficulty());
    }

    @Test
    void subjectAcceptsHardDifficulty() {
        Subject subject = new Subject(1, "Compiladores", "HARD");
        assertEquals("HARD", subject.getDifficulty());
    }

    @Test
    void subjectRejectsInvalidDifficulty() {
        assertThrows(IllegalArgumentException.class,
                () -> new Subject(1, "Física", "EXTREME"));
    }
}
