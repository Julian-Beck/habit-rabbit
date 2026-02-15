package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link TrackerEntity}.
 * Extends {@link JpaRepository} to provide standard CRUD operations and
 * custom query methods.
 */
@Repository
public interface TrackerRepository extends JpaRepository<TrackerEntity, Long> {

    /**
     * Finds a completion record for a specific habit on a specific date.
     * Primarily used to check if the task is already "done" for today.
     *
     * @param habit          the habit to check
     * @param completingDate the specific date of completion
     * @return an Optional containing the record if the habit was completed on that date
     */
    Optional<TrackerEntity> findByHabitAndCompletingDate(
            HabitEntity habit,
            LocalDate completingDate
    );

    /**
     * Tells if a specific habit exits for a specific completing date.
     *
     * @param habit             the habit to check
     * @param completingDate    the specific date of completion
     * @return true if habit exists or false if not
     */
    boolean existsByHabitAndCompletingDate(
            HabitEntity habit,
            LocalDate completingDate
    );

    /**
     * Counts how many times a habit has been completed after a specific date.
     * Essential for weekly habits.
     *
     * @param habit          the habit to track
     * @param completingDate the threshold date (e.g. start of the week)
     * @return the total number of completions since the given date
     */
    long countByHabitAndCompletingDateAfter(
            HabitEntity habit,
            LocalDate completingDate
    );

    /**
     * Count how many trackers exist for a user.
     *
     * @param userId    the specific user
     * @return the total number of completed habits
     */
    long countByUser_Id(long userId);


    /**
     * Checks if any completion record exists for the given habit.
     *
     * @param habit the habit to check
     * @return true if at least one tracker entry exists for this habit
     */
    boolean existsByHabit(HabitEntity habit);

    /**
     * Deletes all tracker for a specific habit.
     * Is used before deleting a habit.
     *
     * @param habitId   the specific habit
     */
    @Transactional
    @Modifying
    void deleteAllByHabitId(long habitId);

    /**
     * Deletes all tracker for a specific user.
     * Used for account deletion.
     *
     * @param userId    tracker will be deleted for this specific user.
     */
    @Transactional
    @Modifying
    void deleteAllByUserId(long userId);
}
