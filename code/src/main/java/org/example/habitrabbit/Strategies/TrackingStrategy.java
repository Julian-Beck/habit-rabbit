package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

public interface TrackingStrategy {
    boolean isDone(HabitEntity habit, TrackerRepository trackerRepository);
}
