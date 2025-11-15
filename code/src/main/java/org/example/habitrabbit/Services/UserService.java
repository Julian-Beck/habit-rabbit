package org.example.habitrabbit.Services;

import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserService {
    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    public UserService(UserRepository userRepository, HabitRepository habitRepository){
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    public List<HabitDTO> getAllHabits(Long userId){
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(this::mapToHabitsDTO)
                .filter(Objects::nonNUll)
                .collect(Collectors.toSet)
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
