package edu.example.studentperformance;

/**
 * Resultado de una predicción: la nota estimada y la estrategia usada.
 */
public record PredictionResult(double predictedGrade, String strategy) {
}
