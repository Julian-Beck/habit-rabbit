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

/**
 * Service class for managing habits.
 * Handles the business logic for creating, retrieving, and deleting habits,
 * including integration with categories and daily progress tracking.
 */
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

    /**
     * Creates a new habit for a specific user.
     * Validates that the habit name is unique for the user and that the
     * specified category exists and belongs to the user.
     *
     * @param userId the ID of the user creating the habit
     * @param dto    the data transfer object containing habit details
     * @return the saved HabitEntity
     * @throws RuntimeException if the name is blank, the habit name exists,
     * the category is not found, or access is forbidden
     */
    public HabitEntity create(Long userId, HabitCreateDTO dto) {
        String name = dto.getName() == null ? null : dto.getName().trim();
        if (name == null || name.isBlank()) {
            throw new RuntimeException("Name must not be blank");
        }
        // optional: uniqueness for each user
        if (habitRepository.existsByNameAndUser_Id(name, userId)) {
            throw new RuntimeException("Habit name already exists");
        }
        // category must exist and be owned by user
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

    /**
     * Retrieves a specific habit, ensuring the requesting user is the owner.
     *
     * @param habitId the ID of the habit to retrieve
     * @param userId  the ID of the user requesting the habit
     * @return the HabitEntity if found and owned by the user
     * @throws RuntimeException if the habit is not found or doesn't belong to the user
     */
    public HabitEntity getByIdForOwner(Long habitId, Long userId) {
        return habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new RuntimeException("Habit %d not found".formatted(habitId)));
    }

    /**
     * Retrieves all habits for a user and calculates their completion status for today.
     *
     * @param userId the ID of the user whose habits are to be retrieved
     * @return a list of HabitEntity objects with updated 'doneForToday' status
     */
    public List<HabitEntity> getAllForUser(Long userId) {
        List<HabitEntity> habits = habitRepository.findAllByUser_Id(userId);

        // calculate doneForToday
        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }
        return habits;
    }

    /**
     * Deletes a habit after verifying ownership.
     *
     * @param habitId the ID of the habit to delete
     * @param userId  the ID of the user requesting deletion
     * @throws RuntimeException if the habit is not found or ownership verification fails
     */
    public void delete(Long habitId, Long userId) {
        HabitEntity habit = habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new RuntimeException("Habit %d not found".formatted(habitId)));

        habitRepository.delete(habit);
    }

    /**
     * Retrieves all habits belonging to a specific category for a user.
     * Validates category ownership and calculates the 'doneForToday' status for each habit.
     *
     * @param userId     the ID of the user
     * @param categoryId the ID of the category filter
     * @return a list of habits belonging to the specified user and category
     * @throws RuntimeException if the category is not found or doesn't belong to the user
     */
    public List<HabitEntity> getAllForUserByCategory(Long userId, Long categoryId) {

        // 1) category must exist
        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        // 2) category must be owned by user
        if (category.getUser() == null || !Objects.equals(category.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        // 3) filter habits for category and user
        List<HabitEntity> habits = habitRepository.findAllByUser_IdAndCategory_Id(userId, categoryId);

        // 4) calculate doneForToday
        for (HabitEntity h : habits) {
            h.setDoneForToday(trackerService.isHabitDone(h));
        }

        return habits;
    }

}

