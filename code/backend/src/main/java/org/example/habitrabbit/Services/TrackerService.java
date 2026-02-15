package org.example.habitrabbit.Services;

import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.PersistenceException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Strategies.DailyStrategy;
import org.example.habitrabbit.Strategies.WeeklyStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Service layer for habit tracking operations.
 *
 * <p>
 * Responsible for creating and deleting {@link TrackerEntity} completion entries
 * (marking habits as done/undone) and for querying tracking state.
 * Ownership checks are enforced so users can only access and modify their own habits.
 * </p>
 *
 * <p>
 * This service throws domain-specific runtime exceptions (e.g. {@link NotFoundException},
 * {@link ForbiddenException}, {@link ConflictException}, {@link ValidationException})
 * which are expected to be mapped to HTTP responses by a global exception handler.
 * </p>
 */
@Service
public class TrackerService {

    private static final Logger log = LoggerFactory.getLogger(TrackerService.class);

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new {@code TrackerService}.
     *
     * @param trackerRepository repository for tracker persistence and queries
     * @param habitRepository    repository for habit persistence and queries
     * @param userRepository     repository for user persistence and queries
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
     *
     * <p>
     * Delegates the calculation to a frequency-specific strategy implementation.
     * Unsupported or missing frequencies result in {@code false}.
     * </p>
     *
     * <p>Supported frequencies:</p>
     * <ul>
     *   <li>{@link FrequencyOfHabit#DAILY}</li>
     *   <li>{@link FrequencyOfHabit#WEEKLY}</li>
     * </ul>
     *
     * @param habit the habit to check
     * @return {@code true} if the habit is considered done according to its frequency, otherwise {@code false}
     * @throws ValidationException if {@code habit} is {@code null}
     */
    public boolean isHabitDone(HabitEntity habit) {
        if (habit == null) {
            throw new ValidationException("Habit must not be null");
        }

        if (habit.getFrequency() == FrequencyOfHabit.DAILY) {
            return new DailyStrategy().isDone(habit, trackerRepository);
        } else if (habit.getFrequency() == FrequencyOfHabit.WEEKLY) {
            return new WeeklyStrategy().isDone(habit, trackerRepository);
        }

        return false;
    }

    /**
     * Marks a habit as done for a given date.
     *
     * <p>Business rules:</p>
     * <ul>
     *   <li>{@code userId} must be valid ({@code > 0}).</li>
     *   <li>{@code habitId} must be valid ({@code > 0}).</li>
     *   <li>{@code date} must not be {@code null}.</li>
     *   <li>The habit must exist.</li>
     *   <li>The habit must belong to the requesting user.</li>
     *   <li>A habit can only be marked as done once per date.</li>
     * </ul>
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @param date    the date to mark as done
     * @return the created {@link TrackerEntity} entry
     * @throws ValidationException  if {@code userId} / {@code habitId} is invalid or {@code date} is {@code null}
     * @throws NotFoundException    if the habit does not exist
     * @throws ForbiddenException   if the habit is not owned by the user
     * @throws ConflictException    if the habit is already marked as done for the given date
     * @throws PersistenceException if persistence fails
     */
    public TrackerEntity markHabitAsDone(long habitId, long userId, LocalDate date) {
        if (userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (habitId <= 0) {
            throw new ValidationException("HabitId must be valid");
        }
        if (date == null) {
            throw new ValidationException("Date must not be null");
        }

        log.info("Mark habit done habitId={} userId={} date={}", habitId, userId, date);

        HabitEntity habit = getHabitForOwner(habitId, userId);

        if (trackerRepository.existsByHabitAndCompletingDate(habit, date)) {
            throw new ConflictException("Habit " + habitId + " already marked as done for " + date);
        }

        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);
        tracker.setUser(habit.getUser());

        try {
            TrackerEntity saved = trackerRepository.save(tracker);
            log.info("Marked habit done habitId={} userId={} -> trackerId={}", habitId, userId, saved.getId());
            return saved;
        } catch (Exception e) {
            log.error("Failed to mark habit done habitId={} userId={} date={}: {}", habitId, userId, date, e.getMessage());
            throw new PersistenceException("Failed to mark habit " + habitId + " as done", e);
        }
    }

    /**
     * Removes a "done" entry for a habit on a given date (undo).
     *
     * <p>Business rules:</p>
     * <ul>
     *   <li>{@code userId} must be valid ({@code > 0}).</li>
     *   <li>{@code habitId} must be valid ({@code > 0}).</li>
     *   <li>{@code date} must not be {@code null}.</li>
     *   <li>The habit must exist and belong to the requesting user.</li>
     *   <li>A tracker entry must exist for the given date.</li>
     * </ul>
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @param date    the date to undo
     * @throws ValidationException  if {@code userId} / {@code habitId} is invalid or {@code date} is {@code null}
     * @throws NotFoundException    if the habit does not exist or no done-entry exists for the date
     * @throws ForbiddenException   if the habit is not owned by the user
     * @throws PersistenceException if deletion fails
     */
    @Transactional
    public void markHabitAsNotDone(long habitId, long userId, LocalDate date) {
        if (userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (habitId <= 0) {
            throw new ValidationException("HabitId must be valid");
        }
        if (date == null) {
            throw new ValidationException("Date must not be null");
        }

        log.info("Undo habit done habitId={} userId={} date={}", habitId, userId, date);

        HabitEntity habit = getHabitForOwner(habitId, userId);

        TrackerEntity tracker = trackerRepository
                .findByHabitAndCompletingDate(habit, date)
                .orElseThrow(() -> new NotFoundException("No done-entry for habit " + habitId + " on " + date));

        try {
            trackerRepository.delete(tracker);
            log.info("Undone habit done habitId={} userId={} -> ok", habitId, userId);
        } catch (Exception e) {
            log.error("Failed to undo done-entry habitId={} userId={} date={}: {}", habitId, userId, date, e.getMessage());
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
     * @throws ValidationException if {@code userId} / {@code habitId} is invalid or {@code date} is {@code null}
     * @throws NotFoundException   if the habit does not exist
     * @throws ForbiddenException  if the habit is not owned by the user
     */
    public boolean isHabitDoneOnDate(long habitId, long userId, LocalDate date) {
        if (userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (habitId <= 0) {
            throw new ValidationException("HabitId must be valid");
        }
        if (date == null) {
            throw new ValidationException("Date must not be null");
        }

        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null ||
                habit.getUser().getId() == null ||
                !Objects.equals(habit.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        return trackerRepository.existsByHabitAndCompletingDate(habit, date);
    }

    /**
     * Returns the total number of done entries for a user.
     *
     * <p>
     * This implementation derives the count from the loaded {@link UserEntity} graph
     * via {@link UserEntity#getTrackerCount()} (iterating over the user's habits and their trackers).
     * The result therefore depends on the availability of the related collections.
     * </p>
     *
     * @param userId the authenticated user's id
     * @return total done-entry count for the user
     * @throws ValidationException if {@code userId} is invalid
     * @throws NotFoundException   if the user does not exist
     */
    public long countAllDoneEntriesForUser(long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        log.debug("Count done entries userId={}", userId);

        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        return trackerRepository.countByUser_Id(userId);
    }

    /**
     * Finds a specific habit for an owner.
     *
     * @param habitId   the specific habit to find
     * @param userId    the habits potential owner
     * @return the specific habit
     */
    private HabitEntity getHabitForOwner(long habitId, long userId) {
        HabitEntity habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));

        if (habit.getUser() == null ||
                habit.getUser().getId() == null ||
                !Objects.equals(habit.getUser().getId(), userId)) {
            log.warn("Forbidden habit access habitId={} userId={}", habitId, userId);
            throw new ForbiddenException("Not owner of habit " + habitId);
        }

        return habit;
    }

    /**
     * Deletes all existing tracker for a habit.
     * @param habitId the habits id
     * @param userId the users id
     * @throws ValidationException if {@code habitId} is invalid
     * @throws ValidationException if {@code userId} is invalid
     **/
    public void deleteAllForHabitAndUser(long habitId, long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");
        if (habitId <= 0) throw new ValidationException("HabitId must be valid");

        trackerRepository.deleteAllByHabitId(habitId);
        log.info("Deleted all tracker entries for habit {} by user {}", habitId, userId);
    }
}


