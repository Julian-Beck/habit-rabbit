package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Implementation of {@link TrackingStrategy} for weekly habits.
 * This strategy determines if a habit has been completed at least once
 * within the current calendar week (starting from Monday).
 */
public class WeeklyStrategy implements TrackingStrategy {
    /**
     * Checks if the habit has been tracked since the most recent Monday.
     * @param habit             the habit to evaluate
     * @param trackerRepository the repository to count completion records
     * @return true if there is at least one tracking entry for this week, false otherwise
     */
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        long count = trackerRepository.countByHabitAndCompletingDateAfter(habit, startOfWeek.minusDays(1));
        return count >= 1;
    }

}
