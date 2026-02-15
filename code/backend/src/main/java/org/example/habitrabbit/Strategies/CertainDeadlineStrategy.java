package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

/**
 * Implementation of {@link TrackingStrategy} for habits with a one-time goal or deadline.
 * This strategy considers a habit "done" if there is at least one tracking entry
 * in the database, regardless of the date.
 */
public class CertainDeadlineStrategy implements TrackingStrategy {

    /**
     * Determines if a deadline-based habit has been completed.
     * @param habit             the habit to check
     * @param trackerRepository the repository to access completion records
     * @return true if the habit has been tracked at least once, false otherwise
     */
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        return trackerRepository.existsByHabit(habit);
    }
}
