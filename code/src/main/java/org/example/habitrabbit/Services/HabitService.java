package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final CategoryRepository categoryRepository;
    private final TrackerService trackerService;

    public HabitService(HabitRepository habitRepository,
                        CategoryRepository categoryRepository,
                        TrackerService trackerService) {
        this.habitRepository = habitRepository;
        this.categoryRepository = categoryRepository;
        this.trackerService = trackerService;
    }

    public HabitEntity create(Long userId, HabitCreateDTO dto) {
        String name = dto.getName().trim();
        String desc = (dto.getDescription() == null || dto.getDescription().isBlank())
                ? null
                : dto.getDescription().trim();

        // optional: uniqueness pro user
        if (habitRepository.existsByNameAndUser_Id(name, userId)) {
            throw new RuntimeException("Habit name already exists");
        }

        // category muss existieren + dem user gehoeren
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(dto.getCategoryId())));

        if (category.getUser() == null || !category.getUser().getId().equals(userId)) {
            throw new RuntimeException("Forbidden");
        }

        HabitEntity habit = new HabitEntity();
        habit.setUser(new UserEntity(userId));
        habit.setName(name);
        habit.setDescription(desc);
        habit.setCategory(category);

        return habitRepository.save(habit);
    }

    public HabitEntity getByIdForOwner(Long habitId, Long userId) {
        return habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new RuntimeException("Habit %d not found".formatted(habitId)));
    }

    public List<HabitEntity> getAllForUser(Long userId) {
        List<HabitEntity> habits = habitRepository.findAllByUser_Id(userId);
        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }
        return habits;
    }

    public List<HabitEntity> getAllForUserByCategory(Long userId, Long categoryId) {
        List<HabitEntity> habits = habitRepository.findAllByUser_IdAndCategory_Id(userId, categoryId);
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
}
