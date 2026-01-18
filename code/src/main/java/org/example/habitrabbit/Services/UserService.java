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

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity findUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    public List<UserEntity> findAllUser() {
        return userRepository.findAll();
    }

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

    public UserEntity deleteUserIfExist(Long userId) {
        Optional<UserEntity> user = userRepository.findById(userId);
        if (user.isPresent()) {
            userRepository.delete(user.get());
            return user.get();
        }
        return null;
    }


    public Long tryLogin(String username, String password) {
        Optional<UserEntity> user = this.userRepository.findByName(username);

        if (user.isPresent() && user.get().getPasswordHash().equals(password)) {
            return user.get().getId();
        }
        return null;
    }



    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        Optional<UserEntity> user = this.userRepository.findById(userId);
        if (user.isPresent() && user.get().getPasswordHash().equals(oldPassword)) {
            user.get().setPasswordHash(newPassword);
            userRepository.save(user.get());
            return true;
        }
        return false;
    }

    public UserEntity updateUser(Long userId, UserUpdateDTO dto) {
        Optional<UserEntity> user = userRepository.findById(userId);
        if(user.isPresent()) {
            user.get().setDescription(dto.getDescription());
            userRepository.save(user.get());
            return user.get();
        }
        return null;
    }

    public UserEntity updateStreakWhenAppOpen(Long userId) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty()) {
            return null;
        }

        UserEntity user = userOpt.get();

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
        userRepository.save(user);

        return user;
    }

}
