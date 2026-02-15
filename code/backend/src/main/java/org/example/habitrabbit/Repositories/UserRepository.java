package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link UserEntity}.
 *
 * <p>
 * Provides standard CRUD operations via {@link JpaRepository}
 * and additional lookup methods for user authentication and registration.
 * </p>
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Retrieves a user by their unique username.
     *
     * @param username the username of the user
     * @return optional containing the user if found
     */
    Optional<UserEntity> findByName(String username);

    /**
     * Checks whether a user with the given username already exists.
     *
     * <p>
     * Typically used during registration to enforce username uniqueness.
     * </p>
     *
     * @param username the username to check
     * @return {@code true} if a user with the given name exists
     */
    boolean existsByName(String username);
}
