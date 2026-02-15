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
 *
 * <p>
 * Provides CRUD operations and additional query methods for
 * checking, counting and validating habit completion entries.
 * </p>
 */
@Repository
public interface TrackerRepository extends JpaRepository<TrackerEntity, Long> {

    /**
     * Retrieves a completion entry for a given habit and date.
     *
     * <p>
     * Typically used to check whether a habit has already been marked as done
     * for a specific day.
     * </p>
     *
     * @param habit          the habit
     * @param completingDate the completion date
     * @return optional containing the tracker entry if it exists
     */
    Optional<TrackerEntity> findByHabitAndCompletingDate(
            HabitEntity habit,
            LocalDate completingDate
    );

    /**
     * Checks whether a completion entry exists for a given habit and date.
     *
     * @param habit          the habit
     * @param completingDate the completion date
     * @return {@code true} if a tracker entry exists
     */
    boolean existsByHabitAndCompletingDate(
            HabitEntity habit,
            LocalDate completingDate
    );

    /**
     * Counts completion entries for a habit after a given date.
     *
     * <p>
     * Used for frequency-based logic (e.g. weekly habit validation).
     * </p>
     *
     * @param habit          the habit
     * @param completingDate the lower bound date (exclusive)
     * @return number of completion entries after the given date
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
     * Retrieves a completion entry by habit id, user id and date.
     *
     * <p>
     * Ensures ownership validation by restricting the lookup
     * to a specific user.
     * </p>
     *
     * @param habitId        id of the habit
     * @param userId         id of the owning user
     * @param completingDate completion date
     * @return optional containing the tracker entry if found
     */
    Optional<TrackerEntity> findByHabit_IdAndHabit_User_IdAndCompletingDate(
            Long habitId,
            Long userId,
            LocalDate completingDate
    );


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
