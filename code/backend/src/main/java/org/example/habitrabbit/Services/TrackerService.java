package org.example.habitrabbit.Services;


import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Strategies.CertainDeadlineStrategy;
import org.example.habitrabbit.Strategies.DailyStrategy;
import org.example.habitrabbit.Strategies.TrackingStrategy;
import org.example.habitrabbit.Strategies.WeeklyStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.PersistenceException;
import org.example.habitrabbit.Exceptions.ValidationException;


import java.time.LocalDate;
import java.util.*;

@Service
public class TrackerService {

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

//    private final Map<FrequencyOfHabit, TrackingStrategy> strategyMap = new HashMap<>();

    public TrackerService(TrackerRepository trackerRepository, HabitRepository habitRepository, UserRepository userRepository) {
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;

//        strategyMap.put(FrequencyOfHabit.DAILY, new DailyStrategy());
//        strategyMap.put(FrequencyOfHabit.WEEKLY, new WeeklyStrategy());
//        strategyMap.put(FrequencyOfHabit.CERTAINDEADLINE, new CertainDeadlineStrategy());
        this.userRepository = userRepository;
    }
//    public boolean isHabitDone(HabitEntity habit) {
//       //richtige strategy holen anhand von frequency
//        TrackingStrategy strategy = strategyMap.get(habit.getFrequency());
//        if (strategy == null) {
//            return false;
//        }
//         return strategy.isDone(habit, trackerRepository);
//
//    }
public boolean isHabitDone(HabitEntity habit) {
    if (habit.getFrequency() == FrequencyOfHabit.DAILY) {
        return new DailyStrategy().isDone(habit, trackerRepository);
    } else if (habit.getFrequency() == FrequencyOfHabit.WEEKLY) {
        return new WeeklyStrategy().isDone(habit, trackerRepository);
    }

    return false;
}


    public TrackerEntity markHabitAsDone(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        // Ownership prüfen
        if (habit.getUser() == null || habit.getUser().getId() == null || habit.getUser().getId() != userId) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        // Schon done?
        if (trackerRepository.existsByHabitAndCompletingDate(habit, date)) {
            throw new ConflictException("Habit " + habitId + " already marked as done for " + date);
        }

        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);
        tracker.setUser(habit.getUser()); // wegen user_id NOT NULL

        try {
            return trackerRepository.save(tracker); // nur EINMAL speichern
        } catch (Exception e) {
            throw new PersistenceException("Failed to mark habit " + habitId + " as done", e);
        }
    }

    @Transactional
    public void markHabitAsNotDone(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null || habit.getUser().getId() == null || habit.getUser().getId() != userId) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        TrackerEntity tracker = trackerRepository.findByHabitAndCompletingDate(habit, date)
                .orElseThrow(() -> new NotFoundException("No done-entry for habit " + habitId + " on " + date));

        try {
            trackerRepository.delete(tracker);
        } catch (Exception e) {
            throw new PersistenceException("Failed to undo done-entry for habit " + habitId + " on " + date, e);
        }
    }

    public boolean isHabitDoneOnDate(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null || habit.getUser().getId() == null || habit.getUser().getId() != userId) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        return trackerRepository.existsByHabitAndCompletingDate(habit, date);
    }

    public long countAllDoneEntriesForUser(long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        return user.getTrackerCount();
    }

}
