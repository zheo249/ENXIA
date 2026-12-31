/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.io.IOException;
/**
 *
 * @author UX54060
 */
public interface GradePredictor {
    
    double requestPrediction(double studyHours, String difficulty)
    
        throws IOException, InterruptedException;
    
}
