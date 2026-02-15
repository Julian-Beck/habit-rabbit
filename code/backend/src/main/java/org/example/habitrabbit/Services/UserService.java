package org.example.habitrabbit.Services;

import jakarta.transaction.Transactional;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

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
    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;

    /**
     * Creates a new {@code UserService}.
     *
     * @param userRepository repository for user persistence and queries
     */
    @Autowired
    public UserService(UserRepository userRepository, TrackerRepository trackerRepository, HabitRepository habitRepository) {
        this.userRepository = userRepository;
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;
    }

    /**
     * Registers a new user if the username is unique.
     *
     * @param dto registration payload containing username and password
     * @return the created user entity
     * @throws ValidationException  if {@code dto} is {@code null} or username/password is blank
     * @throws ConflictException    if the username already exists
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
     * Authenticates a user by username and password.
     *
     * <p>
     * The provided password is compared to the stored value in {@link UserEntity#getPasswordHash()}.
     * </p>
     *
     * @param username the username
     * @param password the password provided by the client
     * @return the user id of the authenticated user
     * @throws ValidationException   if username or password is blank
     * @throws UnauthorizedException if credentials are invalid
     */
    public long tryLogin(String username, String password) {
        String name = username == null ? null : username.trim();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Username must not be blank");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password must not be blank");
        }

        UserEntity user = userRepository.findByName(name)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        String hash = user.getPasswordHash();
        if (hash == null || !hash.equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        log.info("Login ok userId={}", user.getId());
        return user.getId();
    }

    /**
     * Updates the password for an existing user.
     *
     * @param userId      the user id
     * @param oldPassword the current password
     * @param newPassword the new password
     * @throws ValidationException   if {@code userId} is invalid or {@code oldPassword}/{@code newPassword} is blank
     * @throws NotFoundException     if the user does not exist
     * @throws UnauthorizedException if {@code oldPassword} is incorrect
     * @throws PersistenceException  if persistence fails
     */
    public void updatePassword(long userId, String oldPassword, String newPassword) {
        if (userId < 1) {
            throw new ValidationException("UserId must be valid");
        }
        if (oldPassword == null || oldPassword.isBlank()) {
            throw new ValidationException("Old password must not be blank");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new ValidationException("New password must not be blank");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        String hash = user.getPasswordHash();
        if (hash == null || !hash.equals(oldPassword)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        user.setPasswordHash(newPassword);

        try {
            userRepository.save(user);
        } catch (Exception e) {
            log.error("Failed to update password userId={}", userId, e);
            throw new PersistenceException("Failed to update password", e);
        }

        log.info("Password updated userId={}", userId);
    }

    /**
     * Persists the user entity after validating the request.
     *
     * <p>
     * Current implementation does not apply any profile changes because {@link UserUpdateDTO}
     * does not define updatable fields yet. This method therefore acts as a placeholder for
     * future profile update functionality while still validating the request and ensuring the user exists.
     * </p>
     *
     * @param userId id of the user to update
     * @param dto    update payload (currently contains no updatable fields)
     * @return persisted {@link UserEntity}
     * @throws ValidationException  if {@code userId} is invalid or {@code dto} is {@code null}
     * @throws NotFoundException    if the user does not exist
     * @throws PersistenceException if saving fails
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
     * @param userId   the authenticated user's id
     * @param password the password confirmation
     * @throws ValidationException   if {@code userId} is invalid or {@code password} is blank
     * @throws NotFoundException     if the user does not exist
     * @throws UnauthorizedException if the password does not match
     * @throws PersistenceException  if deletion fails
     */
    @Transactional
    public void deleteUserWithPasswordConfirmation(long userId, String password) {
        if (userId < 1) {
            throw new ValidationException("UserId must be valid");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password must not be blank");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        String hash = user.getPasswordHash();
        if (hash == null || !hash.equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        try {
            trackerRepository.deleteAllByUserId(userId);
            habitRepository.deleteAllByUserId(userId);
            userRepository.delete(user);
        } catch (Exception e) {
            log.error("Failed to delete user userId={}", userId, e);
            throw new PersistenceException("Failed to delete user", e);
        }

        log.info("User deleted userId={}", userId);
    }

    /**
     * Updates the user's login streak when the app is opened.
     *
     * <p>Rules:</p>
     * <ul>
     *     <li>If the user already logged in today, no changes are applied and nothing is persisted.</li>
     *     <li>If this is the first login (no previous date), the streak is set to 1.</li>
     *     <li>If the last login was yesterday, the streak is incremented.</li>
     *     <li>Otherwise, the streak is reset to 0.</li>
     * </ul>
     *
     * <p>
     * If an update is performed, {@code lastLoginDate} is set to today and the user is persisted.
     * </p>
     *
     * @param userId the user id
     * @return the updated user entity
     * @throws ValidationException   if {@code userId} is invalid
     * @throws NotFoundException     if the user does not exist
     * @throws PersistenceException  if persistence fails
     */
    public UserEntity updateStreakWhenAppOpen(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("UserId must be valid");
        }

        log.info("Update login streak userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        LocalDate today = LocalDate.now();
        LocalDate lastLogin = user.getLastLoginDate();

        if (lastLogin != null && lastLogin.equals(today)) {
            log.info("Login streak unchanged userId={} (already logged today)", userId);
            return user;
        }

        if (lastLogin == null) {
            user.setLoginStreak(1);
        } else if (lastLogin.plusDays(1).equals(today)) {
            user.setLoginStreak(user.getLoginStreak() + 1);
        } else {
            user.setLoginStreak(0);
        }

        user.setLastLoginDate(today);

        try {
            UserEntity saved = userRepository.save(user);
            log.info("Login streak updated userId={} streak={}", userId, saved.getLoginStreak());
            return saved;
        } catch (Exception e) {
            log.error("Failed to update login streak userId={}", userId, e);
            throw new PersistenceException("Failed to update login streak for user " + userId, e);
        }
    }
}

