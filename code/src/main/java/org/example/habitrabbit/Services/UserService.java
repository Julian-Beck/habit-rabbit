package org.example.habitrabbit.Services;

import jakarta.validation.constraints.NotNull;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

//import java.lang.ScopedValue;
// nicht benutzt
import java.util.Optional;

@Repository
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserEntity> findUserByUsername(String username) {
        return this.userRepository.findByUsername(username);
    }

    public Optional<UserEntity> findUserById(@NotNull Long userId) {
        return this.userRepository.findById(userId);
    }

    public boolean saveUserIfUnique(UserEntity userEntity) {
        if (userRepository.findByUsername(userEntity.getUsername()).isEmpty()) {
            userRepository.save(userEntity);
            return true;
        }
        return false;
    }

    public boolean deleteUserIfExist(String username) {
        Optional<UserEntity> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            userRepository.delete(user.get());
            return true;
        }
        return false;
    }

    public boolean tryLogin(String username, String password) {
        Optional<UserEntity> user = this.userRepository.findByUsername(username);
        return user.isPresent() && user.get().getPasswordHash().equals(password);
    }

    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        Optional<UserEntity> user = this.userRepository.findByUsername(username);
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
