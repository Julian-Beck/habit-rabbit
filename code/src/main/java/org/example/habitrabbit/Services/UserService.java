package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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
}
