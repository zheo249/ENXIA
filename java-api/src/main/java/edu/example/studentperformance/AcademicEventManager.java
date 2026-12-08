/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Acer
 */
public class AcademicEventManager {

    private final List<AcademicEventObserver> observers;

    public AcademicEventManager() {
        observers = new ArrayList<>();
    }

    public void addObserver(AcademicEventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(AcademicEventObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(AcademicEvent event) {
        for (AcademicEventObserver observer : observers) {
            try {
                observer.update(event);
            } catch (RuntimeException exception) {
                System.err.println("Error al notificar a un observador:");
                exception.printStackTrace();
            }
        }
    }
}

