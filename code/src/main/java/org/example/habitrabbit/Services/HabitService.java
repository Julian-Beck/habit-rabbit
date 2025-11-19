package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.DTOs.HabitDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HabitService {
    private final HabitRepository habitRepository;
    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    public HabitEntity createHabitIfUnique(HabitCreateDTO dto) {
        HabitEntity habit = new HabitEntity();
        habit.setName(dto.getName());
        habit.setDescription(dto.getDescription());
        UserEntity user =  new UserEntity();
        user.setId(dto.getUserId());
        habit.setUser(user);

        habitRepository.save(habit);
        return habit;
    }

    public HabitEntity deleteHabitIfExists(Long id) {
        Optional<HabitEntity> habit = habitRepository.findById(id);

        if (habit.isPresent()) {
            habitRepository.deleteById(id);
            return habit.get();
        }
        return null;
    }

    public Optional<HabitEntity> findHabitById(Long id) {
        return habitRepository.findById(id);
    }

    public List<HabitEntity> getAllHabitsForUser(Long userId) {
        Optional<List<HabitEntity>> habits = habitRepository.findAllByUserId(userId);
        return habits.orElse(null);
    }


    private HabitDTO mapToHabitDTO(HabitEntity entity) {
        HabitDTO dto = new HabitDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        //dto.setCategory(entity.getCategory().getId());
        return dto;
    }
}
