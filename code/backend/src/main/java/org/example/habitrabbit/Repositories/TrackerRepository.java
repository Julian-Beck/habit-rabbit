package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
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

    Optional<TrackerEntity> findByHabit_IdAndHabit_User_IdAndCompletingDate(
            Long habitId,
            Long userId,
            LocalDate completingDate
    );

    boolean existsByHabit_IdAndHabit_User_IdAndCompletingDate(
            Long habitId,
            Long userId,
            LocalDate completingDate
    );

    long countByHabit_User_Id(Long userId);


    /**
     * Checks if any completion record exists for the given habit.
     *
     * @param habit the habit to check
     * @return true if at least one tracker entry exists for this habit
     */
    boolean existsByHabit(HabitEntity habit);
}
