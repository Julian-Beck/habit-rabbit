package org.example.habitrabbit.Strategies;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.TrackerRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeeklyStrategy implements TrackingStrategy {
    @Override
    public boolean isDone(HabitEntity habit, TrackerRepository trackerRepository) {
        //  Montag der aktuellen Woche finden
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);

        // zählen wie oft seit montag (durch -1) erledigt wurde
        long count = trackerRepository.countByHabitAndCompletingDateAfter(habit, startOfWeek.minusDays(1));

        //Wenn mind 1x gemacht --> Erledigt
        return count >= 1;
    }

}
