package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HabitService {
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

    private final TrackerService trackerService;

    public HabitService(HabitRepository habitRepository, UserRepository userRepository, TrackerService trackerService) {
        this.habitRepository = habitRepository;
        this.userRepository = userRepository;
        this.trackerService = trackerService;
    }

    public HabitEntity createHabitIfUnique(Long userId, HabitCreateDTO dto) {
        HabitEntity habit = new HabitEntity();
        Optional<UserEntity> user =  userRepository.findById(userId);
        if (user.isPresent() && dto.getName()!=null) {
            habit.setUser(new UserEntity(user.get().getId()));
            habit.setName(dto.getName());
            habit.setDescription(dto.getDescription());
            if (dto.getCategoryId() != null) {
                habit.setCategory(new CategoryEntity(dto.getCategoryId()));
            }
        }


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

    public HabitEntity getHabitIfOwner(Long habitId, Long userId) {
        Optional<HabitEntity> habit = habitRepository.findById(habitId);
        if (habit.isPresent() && habit.get().getUser().getId().equals(userId)) {
            return habit.get();
        }
        return null;
    }

    public List<HabitEntity> getAllHabitsForUser(Long userId) {
        List<HabitEntity> habits = habitRepository.findAllByUserId(userId).orElse(new ArrayList<>());
        for (int i = 0; i < habits.size(); i++) {
            HabitEntity habit = habits.get(i);
            habit.setDoneForToday(trackerService.isHabitDone(habit));
        }
        return habits;
    }
}
