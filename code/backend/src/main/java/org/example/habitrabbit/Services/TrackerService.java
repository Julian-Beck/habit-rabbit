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

import java.time.LocalDate;
import java.util.*;
/**
 * Service responsible for tracking the completion of habits.
 * Manages tracker entries and evaluates if habits are completed based on their
 * specific frequency strategies (Daily, Weekly, etc.).
 */
@Service
public class TrackerService {

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

    public TrackerService(TrackerRepository trackerRepository, HabitRepository habitRepository, UserRepository userRepository) {
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;
        this.userRepository = userRepository;
    }

    /**
     * Determines if a habit is considered "done" based on its frequency strategy.
     * For daily habits, it checks today's entries; for weekly, it evaluates the current week.
     *
     * @param habit the HabitEntity to check
     * @return true if the habit meets the completion criteria of its strategy, false otherwise
     */
    public boolean isHabitDone(HabitEntity habit) {
        if (habit.getFrequency() == FrequencyOfHabit.DAILY) {
            return new DailyStrategy().isDone(habit, trackerRepository);
        } else if (habit.getFrequency() == FrequencyOfHabit.WEEKLY) {
            return new WeeklyStrategy().isDone(habit, trackerRepository);
        }
        return false;
    }

    /**
     * Marks a specific habit as completed for a given date.
     * Creates a new TrackerEntity if the habit exists and hasn't been marked yet.
     *
     * @param habitId the ID of the habit to mark
     * @param date    the date on which the habit was completed
     * @return an Optional containing the new TrackerEntity, or empty if habit not found or already marked
     */
    public Optional<TrackerEntity> markHabitAsDone(Long habitId, LocalDate date) {
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return Optional.empty();
        }

        HabitEntity habit = habitOptional.get();

        Optional<TrackerEntity> existingTracker = trackerRepository.findByHabitAndCompletingDate(habit, date);
        if (existingTracker.isPresent()) {
            return Optional.empty();

        }
        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);

        tracker.setUser(habit.getUser());
        trackerRepository.save(tracker);

        return Optional.of(trackerRepository.save(tracker));
    }

    /**
     * Unmarks a habit as completed for a specific date (removes the tracker entry).
     *
     * @param habitId the ID of the habit to unmark
     * @param date    the date of the entry to be removed
     * @return true if an entry was found and deleted, false otherwise
     */
    @Transactional
    public boolean markHabitAsNotDone(Long habitId, LocalDate date) {
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();

        Optional<TrackerEntity> trackerToRemove = trackerRepository.findByHabitAndCompletingDate(habit, date);

        if (trackerToRemove.isPresent()) {
            trackerRepository.delete(trackerToRemove.get());
            return true;
        }
        return false;

    }

    /**
     * Checks if a specific habit has a completion entry for a specific date.
     *
     * @param habitId the ID of the habit to check
     * @param date    the date to inspect
     * @return true if a tracker entry exists for that date, false otherwise
     */
    public boolean isHabitDoneOnDate(Long habitId, LocalDate date) {
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();
        return trackerRepository.findByHabitAndCompletingDate(habit, date).isPresent();
    }

    /**
     * Retrieves the total count of completed habit entries for a specific user.
     *
     * @param userId the ID of the user
     * @return the total number of tracker entries, or -1 if the user is not found
     */
    public long countAllDoneEntriesForUser(Long userId) {
        Optional<UserEntity> user = userRepository.findById(userId);
        return user.map(UserEntity::getTrackerCount).orElse(-1L);
    }
}
