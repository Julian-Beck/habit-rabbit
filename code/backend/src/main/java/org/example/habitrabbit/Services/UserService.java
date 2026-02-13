package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDate;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
/**
 * Service class for managing users.
 * Handles authentication, registration, profile updates, and the tracking
 * of user activity streaks.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param userId the ID of the user to find
     * @return the UserEntity if found, or null otherwise
     */
    public UserEntity findUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    /**
     * Retrieves a list of all registered users.
     *
     * @return a list containing all UserEntity objects
     */
    public List<UserEntity> findAllUser() {
        return userRepository.findAll();
    }

    /**
     * Creates a new user if the chosen username is not already taken.
     *
     * @param dto the registration data containing username, password, and description
     * @return the saved UserEntity if successful, or null if the username already exists
     */
    public UserEntity createUserIfUnique(UserRegisterDTO dto) {
        if (userRepository.findByName(dto.getUsername()).isEmpty()) {
            UserEntity user = new UserEntity();
            user.setName(dto.getUsername());
            user.setPasswordHash(dto.getPassword());
            user.setDescription(dto.getDescription());

            userRepository.save(user);
            return user;
        }
        return null;
    }

    /**
     * Deletes a user from the system if they exist.
     *
     * @param userId the ID of the user to delete
     * @return the deleted UserEntity if it existed, or null otherwise
     */
    public UserEntity deleteUserIfExist(Long userId) {
        Optional<UserEntity> user = userRepository.findById(userId);
        if (user.isPresent()) {
            userRepository.delete(user.get());
            return user.get();
        }
        return null;
    }

    /**
     * Authenticates a user based on username and password.
     *
     * @param username the username provided during login
     * @param password the password provided during login
     * @return the user's ID if credentials match, or null if authentication fails
     */
    public Long tryLogin(String username, String password) {
        Optional<UserEntity> user = this.userRepository.findByName(username);

        if (user.isPresent() && user.get().getPasswordHash().equals(password)) {
            return user.get().getId();
        }
        return null;
    }

    /**
     * Updates a user's password after verifying the old password.
     *
     * @param userId      the ID of the user
     * @param oldPassword the current password for verification
     * @param newPassword the new password to be set
     * @return true if the password was successfully updated, false if old password was incorrect
     */
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        Optional<UserEntity> user = this.userRepository.findById(userId);
        if (user.isPresent() && user.get().getPasswordHash().equals(oldPassword)) {
            user.get().setPasswordHash(newPassword);
            userRepository.save(user.get());
            return true;
        }
        return false;
    }

    /**
     * Updates the profile information (description) of a user.
     *
     * @param userId the ID of the user to update
     * @param dto    the data containing the new description
     * @return the updated UserEntity, or null if the user was not found
     */
    public UserEntity updateUser(Long userId, UserUpdateDTO dto) {
        Optional<UserEntity> user = userRepository.findById(userId);
        if(user.isPresent()) {
            user.get().setDescription(dto.getDescription());
            userRepository.save(user.get());
            return user.get();
        }
        return null;
    }

    /**
     * Updates the user's login streak when the application is opened.
     * Increments the streak if the last login was yesterday, resets it if
     * a day was missed, and sets the streak to 1 for the very first login.
     *
     * @param userId the ID of the user
     * @return the updated UserEntity with the new streak and last login date
     */
    public UserEntity updateStreakWhenAppOpen(Long userId) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty()) {
            return null;
        }

        UserEntity user = userOpt.get();

        LocalDate today = LocalDate.now();
        LocalDate lastLogin = user.getLastLoginDate();

        if (lastLogin != null && lastLogin.equals(today)) {
            return user;
        }

        if (lastLogin == null) {
            user.setLoginStreak(1);
        }
        else if (lastLogin.plusDays(1).equals(today)) {
            user.setLoginStreak(user.getLoginStreak() + 1);
        }
        else if (!lastLogin.equals(today)) {
            user.setLoginStreak(0);
        }

        user.setLastLoginDate(today);
        userRepository.save(user);

        return user;
    }

}
