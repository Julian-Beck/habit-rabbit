package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    public UserService(UserRepository userRepository, HabitRepository habitRepository) {
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    public List<HabitDTO> getAllHabits(Long userId) {
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(this::mapToHabitDTO)
                .filter(Objects::nonNUll)
                .collect(Collectors.toList());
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
