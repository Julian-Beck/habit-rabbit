package org.example.habitrabbit.Services;


import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Strategies.DailyStrategy;
import org.example.habitrabbit.Strategies.WeeklyStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.util.*;

/**
 * Service layer for habit tracking operations.
 * <p>
 * Responsible for marking habits as done/undone on specific dates and for querying tracking state.
 * Ownership checks are enforced to ensure that users can only access and modify their own habits.
 * </p>
 *
 * <p>
 * All methods throw domain-specific {@link AppException} types that are mapped to HTTP responses
 * by the global exception handler.
 * </p>
 */
@Service
public class TrackerService {

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new {@code TrackerService}.
     *
     * @param trackerRepository repository for tracking persistence and queries
     * @param habitRepository   repository for habit persistence and queries
     * @param userRepository    repository for user persistence and queries
     */
    public TrackerService(
            TrackerRepository trackerRepository,
            HabitRepository habitRepository,
            UserRepository userRepository
    ) {
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;
        this.userRepository = userRepository;
    }

    /**
     * Determines whether a habit is currently considered "done" according to its configured frequency.
     * <p>
     * Currently supported frequencies:
     * <ul>
     *     <li>{@link FrequencyOfHabit#DAILY}</li>
     *     <li>{@link FrequencyOfHabit#WEEKLY}</li>
     * </ul>
     * Unsupported frequencies return {@code false}.
     * </p>
     *
     * @param habit the habit to check
     * @return {@code true} if the habit is considered done according to its frequency, otherwise {@code false}
     * @throws ValidationException if {@code habit} is {@code null}
     */
    public boolean isHabitDone(HabitEntity habit) {
        if (habit == null) throw new ValidationException("Habit must not be null");

        if (habit.getFrequency() == FrequencyOfHabit.DAILY) {
            return new DailyStrategy().isDone(habit, trackerRepository);
        } else if (habit.getFrequency() == FrequencyOfHabit.WEEKLY) {
            return new WeeklyStrategy().isDone(habit, trackerRepository);
        }

        return false;
    }

    /**
     * Marks a habit as done for a given date.
     * <p>
     * Business rules:
     * <ul>
     *     <li>The habit must exist.</li>
     *     <li>The habit must belong to the given user.</li>
     *     <li>A habit can only be marked as done once per date.</li>
     * </ul>
     * </p>
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @param date    the date to mark as done
     * @return the created {@link TrackerEntity} entry
     * @throws ValidationException if {@code date} is {@code null}
     * @throws NotFoundException   if the habit does not exist
     * @throws ForbiddenException  if the habit is not owned by the user
     * @throws ConflictException   if the habit is already marked as done for the given date
     * @throws PersistenceException if persistence fails
     */
    public TrackerEntity markHabitAsDone(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null || habit.getUser().getId() == null || !Objects.equals(habit.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        if (trackerRepository.existsByHabitAndCompletingDate(habit, date)) {
            throw new ConflictException("Habit " + habitId + " already marked as done for " + date);
        }

        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);
        tracker.setUser(habit.getUser());

        try {
            return trackerRepository.save(tracker);
        } catch (Exception e) {
            throw new PersistenceException("Failed to mark habit " + habitId + " as done", e);
        }
    }

    /**
     * Removes a "done" entry for a habit on a given date (undo).
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @param date    the date to undo
     * @throws ValidationException if {@code date} is {@code null}
     * @throws NotFoundException   if the habit does not exist, or no done-entry exists for the given date
     * @throws ForbiddenException  if the habit is not owned by the user
     * @throws PersistenceException if deletion fails
     */
    @Transactional
    public void markHabitAsNotDone(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null || habit.getUser().getId() == null || !Objects.equals(habit.getUser().getId(), userId)) {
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

    /**
     * Checks whether a habit is marked as done on a given date.
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @param date    the date to check
     * @return {@code true} if a done-entry exists for the given date, otherwise {@code false}
     * @throws ValidationException if {@code date} is {@code null}
     * @throws NotFoundException   if the habit does not exist
     * @throws ForbiddenException  if the habit is not owned by the user
     */
    public boolean isHabitDoneOnDate(long habitId, long userId, LocalDate date) {
        if (date == null) throw new ValidationException("Date must not be null");

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null || habit.getUser().getId() == null || !Objects.equals(habit.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        return trackerRepository.existsByHabitAndCompletingDate(habit, date);
    }

    /**
     * Returns the total number of done entries for a user.
     *
     * @param userId the authenticated user's id
     * @return the total done-entry count for the user
     * @throws NotFoundException if the user does not exist
     */
    public long countAllDoneEntriesForUser(long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        return user.getTrackerCount();
    }
}
