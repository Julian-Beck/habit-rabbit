package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserEntity> findUserByUsername(String username) {
        return this.userRepository.findByName(username);
    }
    public UserEntity createUserIfUnique(UserRegisterDTO dto) {
        if (userRepository.findByName(dto.getName()).isEmpty()) {
            UserEntity user = new UserEntity();
            user.setName(dto.getName());
            user.setPasswordHash(dto.getPassword());
            user.setDescription(dto.getDescription());

            userRepository.save(user);
            return user;
        }
        return null;
    }

    public UserEntity deleteUserIfExist(String username) {
        Optional<UserEntity> user = userRepository.findByName(username);
        if (user.isPresent()) {
            userRepository.delete(user.get());
            return user.get();
        }
        return null;
    }

    public boolean tryLogin(String username, String password) {
        Optional<UserEntity> user = this.userRepository.findByName(username);
        return user.isPresent() && user.get().getPasswordHash().equals(password);
    }

    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        Optional<UserEntity> user = this.userRepository.findByName(username);
        if (user.isPresent() && user.get().getPasswordHash().equals(oldPassword)) {
            user.get().setPasswordHash(newPassword);
            userRepository.save(user.get());
            return true;
        }
        return false;
    }

    public void updateUser(UserEntity userEntity) {
        userRepository.save(userEntity);
    }
}
