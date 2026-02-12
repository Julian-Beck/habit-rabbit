package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }

    public List<UserEntity> findAllUser() {
        return userRepository.findAll();
    }

    public UserEntity createUserIfUnique(UserRegisterDTO dto) {
        String name = dto.getUsername() == null ? null : dto.getUsername().trim();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Username must not be blank");
        }

        if (userRepository.findByName(name).isPresent()) {
            throw new ConflictException("Username already exists");
        }

        UserEntity user = new UserEntity();
        user.setName(name);
        user.setPasswordHash(dto.getPassword());
        user.setDescription(dto.getDescription());

        try {
            return userRepository.save(user);
        } catch (Exception e) {
            throw new PersistenceException("Failed to create user", e);
        }
    }

    public UserEntity deleteUserIfExist(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        try {
            userRepository.delete(user);
            return user;
        } catch (Exception e) {
            throw new PersistenceException("Failed to delete user " + userId, e);
        }
    }


    public long tryLogin(String username, String password) {
        String name = username == null ? null : username.trim();
        if (name == null || name.isBlank()) throw new ValidationException("Username must not be blank");
        if (password == null || password.isBlank()) throw new ValidationException("Password must not be blank");

        UserEntity user = userRepository.findByName(name)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!user.getPasswordHash().equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }
        return user.getId();
    }

    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new ValidationException("New password must not be blank");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        if (!user.getPasswordHash().equals(oldPassword)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        user.setPasswordHash(newPassword);
        try {
            userRepository.save(user);
        } catch (Exception e) {
            throw new PersistenceException("Failed to update password", e);
        }
    }

    public UserEntity updateUser(Long userId, UserUpdateDTO dto) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        user.setDescription(dto.getDescription());

        try {
            return userRepository.save(user);
        } catch (Exception e) {
            throw new PersistenceException("Failed to update user " + userId, e);
        }
    }
    public void deleteUserWithPasswordConfirmation(Long userId, String password) {
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password must not be blank");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        if (!user.getPasswordHash().equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        try {
            userRepository.delete(user);
        } catch (Exception e) {
            throw new PersistenceException("Failed to delete user " + userId, e);
        }
    }

    public UserEntity updateStreakWhenAppOpen(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));


        LocalDate today = LocalDate.now();
        LocalDate lastLogin = user.getLastLoginDate();

        //wenn schon angemeldet heute war, direkt raus
        if (lastLogin != null && lastLogin.equals(today)) {
            return user;
        }

        if (lastLogin == null) {
            // aller erster Appstart
            user.setLoginStreak(1);
        }
        else if (lastLogin.plusDays(1).equals(today)) {
            // wenn gestern aktiv → STREAK +1
            user.setLoginStreak(user.getLoginStreak() + 1);
        }
        else if (!lastLogin.equals(today)) {
            //  wenn einmal verpennt → 0
            user.setLoginStreak(0);
        }
        // lastLogin == heute → nichts tun

        user.setLastLoginDate(today);
        try {
            userRepository.save(user);
            return user;
        } catch (Exception e) {
            throw new PersistenceException("Failed to update login streak for user " + userId, e);
        }

    }

}
