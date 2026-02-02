package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link CategoryEntity}.
 * Extends {@link JpaRepository} to provide standard CRUD operations and
 * custom query methods.
 */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    /**
     * Finds a category by its exact name.
     *
     * @param name the name to search for
     * @return an Optional containing the category if found, or empty otherwise
     */
    Optional<CategoryEntity> findByName(String name);

    /**
     * Retrieves all categories belonging to a specific user.
     *
     * @param userId the ID of the user whose categories should be fetched
     * @return a list of categories associated with the given user ID
     */
    List<CategoryEntity> findAllByUser_Id(Long userId);

    /**
     * Checks if a category with a specific name already exists for a given user.
     * Used to prevent duplicate category names within a single user's profile.
     *
     * @param name   the category name to check
     * @param userId the ID of the user
     * @return true if a matching category exists, false otherwise
     */
    boolean existsByNameAndUser_Id(String name, Long userId);
}

