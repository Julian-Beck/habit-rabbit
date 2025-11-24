package org.example.habitrabbit.Services;

import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.DTOs.HabitDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Optional;

@Repository
public class UserService {
    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    public UserService(UserRepository userRepository, HabitRepository habitRepository) {
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    public Optional<UserEntity> findUserByUsername(String username) {
        return this.userRepository.findByUsername(username);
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

    public Set<String> getAllCategories(Long userId) {
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(HabitEntity::getCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        }

    private HabitDTO mapToHabitDTO(HabitEntity entity) {
        HabitDTO dto = new HabitDTO();
        dto.setId(entity.getHabitId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCategory(entity.getCategory());
        return dto;
    }

    public List<HabitDTO> getAllHabits(Long userId){
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(this::mapToHabitsDTO)
                .filter(Objects::nonNUll)
                .collect(Collectors.toSet);
    }

    public Set<String> getAllCategories(Long userId) {
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(HabitEntity::getCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private HabitDTO mapToHabitDTO(HabitEntity entity){
        HabitDTO dto =new HabitDTO();
        dto.setId(entity.getHabitId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCategory(entity.getCategory());
        return dto;
    }
}
