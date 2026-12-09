/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

/**
 *
 * @author Acer
 */

public class ActivityObserver implements AcademicEventObserver {

    private final ActivityRepository activityRepository;

    public ActivityObserver(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @Override
    public void update(AcademicEvent event) {
        activityRepository.save(event);
    }
}

