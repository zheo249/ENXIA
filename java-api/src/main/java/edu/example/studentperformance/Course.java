package edu.example.studentperformance;

/**
 * Representa un curso académico y sus fechas de inicio y fin.
 */
public class Course {
    private int id;
    private String name;
    private String startDate;
    private String endDate;

    public Course() {
    }

    public Course(int id, String name, String startDate, String endDate) {
        validateName(name);
        validateDates(startDate, endDate);
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        
        if(endDate == null || endDate.isBlank()){
        
            throw new IllegalArgumentException("La fecha inicial es obligatorio");
        }
        if(this.startDate!= null && !this.startDate.isBlank()){
            
            validateDates(this.startDate, endDate);
        }
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        if(endDate == null || endDate.isBlank()){
        
            throw new IllegalArgumentException("La fecha final es obligatorio");
        }
        if(this.startDate!= null && !this.startDate.isBlank()){
            
            validateDates(this.startDate, endDate);
        }
        this.endDate = endDate;
    }
    private void validateName(String name) {
    if (name == null || name.trim().isEmpty()) {
        throw new IllegalArgumentException("El nombre del curso es obligatorio");
        }
    }
    
    private void validateDates(String startDate, String endDate) {
    if (startDate == null) {
        throw new IllegalArgumentException("La fecha de inicio no puede ser nula");
    }
    if (endDate == null) {
        throw new IllegalArgumentException("La fecha de fin no puede ser nula");
    }
    java.time.LocalDate start = java.time.LocalDate.parse(startDate);
    java.time.LocalDate end = java.time.LocalDate.parse(endDate);
    if (!end.isAfter(start)) {
        throw new IllegalArgumentException("La fecha de fin debe ser posterior a la de inicio");
        }
    }
}