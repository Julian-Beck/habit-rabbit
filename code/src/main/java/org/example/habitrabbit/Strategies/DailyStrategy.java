package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

import java.time.LocalDate;

/**
 * Implementation of {@link TrackingStrategy} for daily habits.
 * This strategy considers a habit "done" if there is at least one tracking entry
 * in the database on the current date.
 */
public class DailyStrategy implements TrackingStrategy {

    /**
     * Determines if a daily habit has been completed.
     * @param habit             the habit to check
     * @param trackerRepository the repository to access completion records
     * @return true if the habit has been tracked today, false otherwise
     */
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        return trackerRepository.findByHabitAndCompletingDate(habit, LocalDate.now()).isPresent();
    }
}