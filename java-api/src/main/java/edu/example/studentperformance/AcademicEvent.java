/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.time.LocalDateTime;

/**
 *
 * @author Acer
 */

public class AcademicEvent {

    public enum EventType {
        NEW_ENROLLMENT,
        NEW_GRADE,
        GRADE_UPDATED
    }

    private EventType type;
    private int studentId;
    private String description;
    private LocalDateTime dateTime;

    // Constructor para crear eventos nuevos.
    public AcademicEvent(EventType type, int studentId, String description) {
        this(type, studentId, description, LocalDateTime.now());
    }

    // Constructor para recuperar eventos guardados en MySQL.
    public AcademicEvent(EventType type, int studentId,
                         String description, LocalDateTime dateTime) {
        this.type = type;
        this.studentId = studentId;
        this.description = description;
        this.dateTime = dateTime;
    }

    public EventType getType() {
        return type;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}