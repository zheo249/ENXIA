/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

/**
 *
 * @author Acer
 */

//Clase q representa una asignatura con 3 datos: id, nombre y dificultad 


public class Subject {

    private int id;
    private String name;
    private String difficulty;

    private static final java.util.Set<String> VALID_DIFFICULTIES = java.util.Set.of("EASY", "MEDIUM", "HARD");

    public Subject(int id, String name, String difficulty) {
        validateName(name);
        validateDifficulty(difficulty);
        this.id = id;
        this.name = name;
        this.difficulty = difficulty;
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

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        validateDifficulty(difficulty);
        this.difficulty = difficulty;
    }
    
    public void validateName(String name){
    
    if(name == null || name.trim().isEmpty()){
        throw new IllegalArgumentException("El nombre de la asignatura es obligatorio");
        
        }
    }
    
    public void validateDifficulty(String difficulty){
    
        if(difficulty == null){
        
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
        
        if(!VALID_DIFFICULTIES.contains(difficulty)){
        
            throw new IllegalArgumentException("Dificultad no valida :(" + difficulty);
        }
    }
}


