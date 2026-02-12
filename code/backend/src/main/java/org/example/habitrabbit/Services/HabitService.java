package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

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
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");
        if (dto == null) throw new ValidationException("Request body must not be null");

        String name = dto.getName() == null ? null : dto.getName().trim();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        if (habitRepository.existsByNameAndUser_Id(name, userId)) {
            throw new ConflictException("Habit name already exists");
        }

        Long categoryId = dto.getCategoryId();
        if (categoryId == null || categoryId <= 0) {
            throw new ValidationException("CategoryId must be valid");
        }

        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category " + categoryId + " not found"));

        if (category.getUser() == null || category.getUser().getId() == null || !Objects.equals(category.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of category " + categoryId);
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        HabitEntity habit = new HabitEntity();
        habit.setUser(user);
        habit.setName(name);
        habit.setCategory(category);

        FrequencyOfHabit freq = dto.getFrequency() != null ? dto.getFrequency() : FrequencyOfHabit.DAILY;
        habit.setFrequency(freq);

        try {
            return habitRepository.save(habit);
        } catch (Exception e) {
            throw new PersistenceException("Failed to create habit", e);
        }
    }

    public HabitEntity getByIdForOwner(Long habitId, Long userId) {
        if (habitId == null || habitId <= 0) throw new ValidationException("HabitId must be valid");
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");

        return habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));
    }

    public List<HabitEntity> getAllForUser(Long userId) {
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");

        List<HabitEntity> habits = habitRepository.findAllByUser_Id(userId);

        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }

        return habits;
    }

    public void delete(Long habitId, Long userId) {
        HabitEntity habit = getByIdForOwner(habitId, userId);

        try {
            habitRepository.delete(habit);
        } catch (Exception e) {
            throw new PersistenceException("Failed to delete habit " + habitId, e);
        }
    }

    public List<HabitEntity> getAllForUserByCategory(Long userId, Long categoryId) {
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");
        if (categoryId == null || categoryId <= 0) throw new ValidationException("CategoryId must be valid");

        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category " + categoryId + " not found"));

        if (category.getUser() == null || category.getUser().getId() == null || !Objects.equals(category.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of category " + categoryId);
        }

        List<HabitEntity> habits = habitRepository.findAllByUser_IdAndCategory_Id(userId, categoryId);

        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }

        return habits;
    }
}
