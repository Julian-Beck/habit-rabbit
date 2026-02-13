package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for user management and authentication.
 * <p>
 * Encapsulates validation and persistence logic for registering users, logging in,
 * updating profiles/passwords, deleting accounts, and maintaining the login streak.
 * </p>
 *
 * <p>
 * Methods throw domain-specific {@link AppException} types that are mapped to HTTP responses
 * by the global exception handler.
 * </p>
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    /**
     * Creates a new {@code UserService}.
     *
     * @param userRepository repository for user persistence and queries
     */
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a user by id.
     *
     * @param userId the user id
     * @return the user entity
     * @throws NotFoundException if the user does not exist
     */
    public UserEntity findUserById(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }

    /**
     * Returns all users in the system.
     *
     * @return list of all users (may be empty)
     */
    public List<UserEntity> findAllUser() {
        log.debug("Load all users");
        return userRepository.findAll();
    }

    /**
     * Registers a new user if the username is unique.
     *
     * @param dto registration payload containing username, password and optional description
     * @return the created user entity
     * @throws ValidationException if the username is blank
     * @throws ConflictException if the username already exists
     * @throws PersistenceException if persistence fails
     */
    public UserEntity createUserIfUnique(UserRegisterDTO dto) {
        if (dto == null) {
            throw new ValidationException("Request body must not be null");
        }

        String name = dto.getUsername() == null ? null : dto.getUsername().trim();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Username must not be blank");
        }

        String password = dto.getPassword();
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password must not be blank");
        }

        log.info("Register user username={}", name);

        if (userRepository.findByName(name).isPresent()) {
            log.warn("Username conflict username={}", name);
            throw new ConflictException("Username already exists");
        }

        UserEntity user = new UserEntity();
        user.setName(name);
        user.setPasswordHash(password);
        user.setDescription(dto.getDescription());

        try {
            UserEntity saved = userRepository.save(user);
            log.info("User registered userId={}", saved.getId());
            return saved;
        } catch (Exception e) {
            log.error("Failed to create user username={}", name, e);
            throw new PersistenceException("Failed to create user", e);
        }
    }

    /**
     * Deletes a user by id if the user exists.
     *
     * @param userId the user id
     * @return the deleted user entity
     * @throws NotFoundException if the user does not exist
     * @throws PersistenceException if deletion fails
     */
    public UserEntity deleteUserIfExist(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }

        log.info("Delete user userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        try {
            userRepository.delete(user);
            log.info("Deleted user userId={} -> ok", userId);
            return user;
        } catch (Exception e) {
            log.error("Failed to delete user userId={}", userId, e);
            throw new PersistenceException("Failed to delete user " + userId, e);
        }
    }

    /**
     * Authenticates a user by username and password.
     *
     * @param username the username
     * @param password the plain-text password
     * @return the user id of the authenticated user
     * @throws ValidationException if username or password is blank
     * @throws UnauthorizedException if credentials are invalid
     */
    public long tryLogin(String username, String password) {
        String name = username == null ? null : username.trim();
        if (name == null || name.isBlank()) throw new ValidationException("Username must not be blank");
        if (password == null || password.isBlank()) throw new ValidationException("Password must not be blank");

        log.info("Login attempt username={}", name);

        UserEntity user = userRepository.findByName(name)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (user.getPasswordHash() == null || !user.getPasswordHash().equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        log.info("Login successful userId={}", user.getId());

        return user.getId();
    }

    /**
     * Updates the password for an existing user.
     *
     * @param userId the user id
     * @param oldPassword the current password
     * @param newPassword the new password
     * @throws ValidationException if {@code newPassword} is blank
     * @throws NotFoundException if the user does not exist
     * @throws UnauthorizedException if {@code oldPassword} is incorrect
     * @throws PersistenceException if persistence fails
     */
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (oldPassword == null || oldPassword.isBlank()) {
            throw new ValidationException("Old password must not be blank");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new ValidationException("New password must not be blank");
        }

        log.info("Update password userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        if (user.getPasswordHash() == null || !user.getPasswordHash().equals(oldPassword)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        user.setPasswordHash(newPassword);

        try {
            userRepository.save(user);
            log.info("Password updated userId={} -> ok", userId);
        } catch (Exception e) {
            log.error("Failed to update password userId={}", userId, e);
            throw new PersistenceException("Failed to update password", e);
        }
    }

    /**
     * Updates a user's profile information (currently: description).
     *
     * @param userId the user id
     * @param dto update payload
     * @return the updated user entity
     * @throws NotFoundException if the user does not exist
     * @throws PersistenceException if persistence fails
     */
    public UserEntity updateUser(Long userId, UserUpdateDTO dto) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (dto == null) {
            throw new ValidationException("Request body must not be null");
        }

        log.info("Update user profile userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        user.setDescription(dto.getDescription());

        try {
            UserEntity saved = userRepository.save(user);
            log.info("Updated user profile userId={} -> ok", userId);
            return saved;
        } catch (Exception e) {
            log.error("Failed to update user userId={}", userId, e);
            throw new PersistenceException("Failed to update user " + userId, e);
        }
    }

    /**
     * Deletes a user account after confirming the password.
     *
     * @param userId the authenticated user's id
     * @param password the password confirmation
     * @throws ValidationException if {@code password} is blank
     * @throws NotFoundException if the user does not exist
     * @throws UnauthorizedException if the password does not match
     * @throws PersistenceException if deletion fails
     */
    public void deleteUserWithPasswordConfirmation(Long userId, String password) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password must not be blank");
        }

        log.info("Delete user with confirmation userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        if (user.getPasswordHash() == null || !user.getPasswordHash().equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        try {
            userRepository.delete(user);
            log.info("Deleted user userId={} -> ok", userId);
        } catch (Exception e) {
            log.error("Failed to delete user userId={}", userId, e);
            throw new PersistenceException("Failed to delete user " + userId, e);
        }
    }

    /**
     * Updates the user's login streak when the app is opened.
     * <p>
     * Rules:
     * <ul>
     *     <li>If the user already logged in today, no changes are applied.</li>
     *     <li>If this is the first login, the streak is set to 1.</li>
     *     <li>If the last login was yesterday, the streak is incremented.</li>
     *     <li>Otherwise, the streak is reset to 0.</li>
     * </ul>
     * The {@code lastLoginDate} is updated to today.
     * </p>
     *
     * @param userId the user id
     * @return the updated user entity
     * @throws NotFoundException if the user does not exist
     * @throws PersistenceException if persistence fails
     */
    public UserEntity updateStreakWhenAppOpen(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        LocalDate today = LocalDate.now();
        LocalDate lastLogin = user.getLastLoginDate();

        if (lastLogin != null && lastLogin.equals(today)) {
            return user;
        }

        if (lastLogin == null) {
            user.setLoginStreak(1);
        } else if (lastLogin.plusDays(1).equals(today)) {
            user.setLoginStreak(user.getLoginStreak() + 1);
        } else if (!lastLogin.equals(today)) {
            user.setLoginStreak(0);
        }

        user.setLastLoginDate(today);

        try {
            userRepository.save(user);
            return user;
        } catch (Exception e) {
            throw new PersistenceException("Failed to update login streak for user " + userId, e);
        }
    }
}

