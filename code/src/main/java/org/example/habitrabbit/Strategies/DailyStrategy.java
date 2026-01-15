package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

import java.time.LocalDate;

public class DailyStrategy implements TrackingStrategy {
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        return trackerRepository.findByHabitAndCompletingDate(habit, LocalDate.now()).isPresent();
    }
}