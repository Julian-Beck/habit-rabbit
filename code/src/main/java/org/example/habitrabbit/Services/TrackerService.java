package org.example.habitrabbit.Services;


import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class TrackerService {

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;

    public TrackerService(TrackerRepository trackerRepository, HabitRepository habitRepository) {
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;
    }

    public Optional<TrackerEntity> markHabitAsDone(Long habitId, LocalDate date) {
        //check if habit exists
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return Optional.empty();
        }
        HabitEntity habit = habitOptional.get(); //habit exists
        //check if habit is already marked as done
        Optional<TrackerEntity> existingTracker = trackerRepository.findByHabitAndCompletingDate(habit, date);
        if (existingTracker.isPresent()) {
            return Optional.empty();

        }
        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);

        //save new entry in database and return
        return Optional.of(trackerRepository.save(tracker));
    }

    public boolean markHabitAsNotDone(Long habitId, LocalDate date) {
        //check if habit exists
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();

        Optional<TrackerEntity> trackerToRemove = trackerRepository.findByHabitAndCompletingDate(habit, date);

        //if checked habit found --> delete
        if (trackerToRemove.isPresent()) {
            trackerRepository.delete(trackerToRemove.get());
            return true;
        }
        return false;

    }
    public boolean isHabitDoneOnDate(Long habitId, LocalDate date) {
        //helpermethod for status
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();
        return trackerRepository.findByHabitAndCompletingDate(habit, date).isPresent();
    }

    public long countAllDoneEntriesForUser(Long userId) {
        return trackerRepository.countAllByUserId(userId);
    }
}
