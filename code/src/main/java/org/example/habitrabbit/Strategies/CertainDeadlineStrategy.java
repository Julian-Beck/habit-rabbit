package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

public class CertainDeadlineStrategy implements TrackingStrategy {
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        //wurde es mal erledigt
        return trackerRepository.existsByHabit(habit);
    }
}
