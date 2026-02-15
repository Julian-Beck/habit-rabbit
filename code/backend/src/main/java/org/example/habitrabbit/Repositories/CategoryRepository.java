package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link CategoryEntity}.
 *
 * <p>
 * Provides CRUD operations via {@link JpaRepository} and additional
 * query methods scoped to a specific user (ownership-based access).
 * </p>
 */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    /**
     * Retrieves all categories owned by a specific user.
     *
     * @param userId the id of the owning user
     * @return list of categories belonging to the user (possibly empty)
     */
    List<CategoryEntity> findAllByUser_Id(Long userId);

    /**
     * Checks whether a category with the given name already exists
     * for a specific user.
     *
     * @param name   the category name
     * @param userId the id of the owning user
     * @return {@code true} if such a category exists, otherwise {@code false}
     */
    boolean existsByNameAndUser_Id(String name, Long userId);

    /**
     * Retrieves a category by its id, restricted to a specific user.
     *
     * <p>
     * Used to enforce ownership validation.
     * </p>
     *
     * @param categoryId the id of the category
     * @param userId     the id of the owning user
     * @return optional containing the category if found and owned by the user
     */
    Optional<CategoryEntity> findByIdAndUser_Id(Long categoryId, Long userId);

    /**
     * Retrieves a category by name for a specific user.
     *
     * @param name   the category name
     * @param userId the id of the owning user
     * @return optional containing the category if found
     */
    Optional<CategoryEntity> findByNameAndUser_Id(String name, Long userId);
}
