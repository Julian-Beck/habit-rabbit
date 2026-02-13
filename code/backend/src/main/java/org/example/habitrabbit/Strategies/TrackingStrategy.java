package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

/**
 * This interface defines the contract for various completion algorithms
 * (e.g. Daily, Weekly, Deadline). By using this strategy pattern, the
 * system can dynamically determine the "done" status of a habit based
 * on its specific frequency requirements.
 */
public interface TrackingStrategy {

    /**
     * Evaluates whether a habit is considered completed according to its specific rules.
     *
     * @param habit             The habit entity to check.
     * @param trackerRepository The repository used to query completion records.
     * @return true if the habit meets its completion criteria, false otherwise.
     */
    boolean isDone(HabitEntity habit, TrackerRepository trackerRepository);
}
