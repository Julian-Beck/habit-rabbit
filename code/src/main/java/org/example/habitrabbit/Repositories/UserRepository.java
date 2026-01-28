package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link UserEntity}.
 * Extends {@link JpaRepository} to provide standard CRUD operations and
 * custom query methods.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, String> {

    /**
     * Retrieves a user by their unique ID.
     *
     * @param userId the numeric ID of the user
     * @return an Optional containing the user if found, or empty otherwise
     */
    Optional<UserEntity> findById(Long userId);

    /**
     * Finds a user by their username.
     *
     * @param username the name of the user to search for
     * @return an Optional containing the user if a match exists
     */
    Optional<UserEntity> findByName(String username);
}
