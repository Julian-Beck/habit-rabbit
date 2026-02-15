package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link HabitEntity}.
 *
 * <p>
 * Provides standard CRUD operations via {@link JpaRepository}
 * and additional query methods restricted to a specific user
 * to enforce ownership-based access.
 * </p>
 */
@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Long> {

    /**
     * Retrieves a habit by its id, restricted to a specific user.
     *
     * <p>
     * Used to ensure that a habit can only be accessed by its owner.
     * </p>
     *
     * @param habitId the id of the habit
     * @param userId  the id of the owning user
     * @return optional containing the habit if found and owned by the user
     */
    Optional<HabitEntity> findByIdAndUser_Id(Long habitId, Long userId);

    /**
     * Retrieves all habits owned by a specific user.
     *
     * @param userId the id of the owning user
     * @return list of habits belonging to the user (possibly empty)
     */
    List<HabitEntity> findAllByUser_Id(Long userId);

    /**
     * Retrieves all habits owned by a specific user and belonging to a given category.
     *
     * @param userId     the id of the owning user
     * @param categoryId the id of the category
     * @return list of matching habits (possibly empty)
     */
    List<HabitEntity> findAllByUser_IdAndCategory_Id(Long userId, Long categoryId);

    /**
     * Checks whether a habit name already exists for a specific user.
     *
     * <p>
     * Used to enforce per-user uniqueness of habit names.
     * </p>
     *
     * @param name   the habit name to check
     * @param userId the id of the owning user
     * @return {@code true} if a habit with the given name already exists for the user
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
