package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final CategoryRepository categoryRepository;
    private final TrackerService trackerService;
    private final UserRepository userRepository;

    public HabitService(HabitRepository habitRepository,
                        CategoryRepository categoryRepository,
                        TrackerService trackerService,
                        UserRepository userRepository) {
        this.habitRepository = habitRepository;
        this.categoryRepository = categoryRepository;
        this.trackerService = trackerService;
        this.userRepository = userRepository;
    }

    public HabitEntity create(Long userId, HabitCreateDTO dto) {
        String name = dto.getName() == null ? null : dto.getName().trim();
        if (name == null || name.isBlank()) {
            throw new RuntimeException("Name must not be blank");
        }
        // optional: uniqueness pro User
        if (habitRepository.existsByNameAndUser_Id(name, userId)) {
            throw new RuntimeException("Habit name already exists");
        }
        // category muss existieren + dem user gehoeren
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(dto.getCategoryId())));
        if (category.getUser() == null || !Objects.equals(category.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }
        HabitEntity habit = new HabitEntity();
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User %d not found".formatted(userId)));
        habit.setUser(user);
        habit.setName(name);
        habit.setCategory(category);
        FrequencyOfHabit freq = dto.getFrequency() != null ? dto.getFrequency() : FrequencyOfHabit.DAILY;
        habit.setFrequency(freq);
        return habitRepository.save(habit);
    }

    public HabitEntity getByIdForOwner(Long habitId, Long userId) {
        return habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new RuntimeException("Habit %d not found".formatted(habitId)));
    }

    public List<HabitEntity> getAllForUser(Long userId) {
        List<HabitEntity> habits = habitRepository.findAllByUser_Id(userId);

        // dein doneForToday berechnen
        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }
        return habits;
    }

    public void delete(Long habitId, Long userId) {
        HabitEntity habit = habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new RuntimeException("Habit %d not found".formatted(habitId)));

        habitRepository.delete(habit);
    }

    public List<HabitEntity> getAllForUserByCategory(Long userId, Long categoryId) {

        // 1) category muss existieren
        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        // 2) category muss dem user gehoeren
        if (category.getUser() == null || !Objects.equals(category.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        // 3) habits nach user + category holen
        List<HabitEntity> habits = habitRepository.findAllByUser_IdAndCategory_Id(userId, categoryId);

        // 4) doneForToday berechnen
        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }

        return habits;
    }

}

