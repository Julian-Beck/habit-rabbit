package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link HabitEntity}.
 * Extends {@link JpaRepository} to provide standard CRUD operations and
 * custom query methods.
 */
@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Long> {

    /**
     * Retrieves a specific habit only if it belongs to the specified user.
     *
     * @param habitId the ID of the habit
     * @param userId  the ID of the owner
     * @return an Optional containing the habit if found and ownership matches
     */
    Optional<HabitEntity> findByIdAndUser_Id(Long habitId, Long userId);

    /**
     * Finds all habits associated with a specific user.
     *
     * @param userId the ID of the user
     * @return a list of all habits owned by the user
     */
    List<HabitEntity> findAllByUser_Id(Long userId);

    /**
     * Filters habits by both owner and category.
     *
     * @param userId     the ID of the user
     * @param categoryId the ID of the category
     * @return a list of matching habits
     */
    List<HabitEntity> findAllByUser_IdAndCategory_Id(Long userId, Long categoryId);

    /**
     * Checks if a habit name is already taken by a specific user.
     * Ensures that habit names are unique within an individual's profile.
     *
     * @param name   the name to check
     * @param userId the ID of the user
     * @return true if the habit name already exists for this user
     */
    boolean existsByNameAndUser_Id(String name, Long userId);

    /**
     * Deletes all habits owned by the user.
     * Used for account deletion.
     *
     * @param userId    habits will be deleted for this specific user
     */
    void deleteAllByUserId(Long userId);
}
