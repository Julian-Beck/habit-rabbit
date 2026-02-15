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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Service layer for managing {@link HabitEntity} instances.
 *
 * <p>
 * Encapsulates validation, ownership checks and persistence operations for habits.
 * Returned habits are enriched with the derived field {@code doneForToday} using {@link TrackerService}.
 * </p>
 *
 * <p>
 * Methods throw domain-specific {@link AppException} types which are mapped to HTTP responses
 * by the global exception handler.
 * </p>
 */
@Service
public class HabitService {

    private static final Logger log = LoggerFactory.getLogger(HabitService.class);

    private final HabitRepository habitRepository;
    private final CategoryRepository categoryRepository;
    private final TrackerService trackerService;
    private final UserRepository userRepository;

    /**
     * Creates a new {@code HabitService}.
     *
     * @param habitRepository     repository for habit persistence and queries
     * @param categoryRepository  repository for category persistence and queries
     * @param trackerService      service used to compute {@code doneForToday}
     * @param userRepository      repository for user persistence and queries
     */
    public HabitService(
            HabitRepository habitRepository,
            CategoryRepository categoryRepository,
            TrackerService trackerService,
            UserRepository userRepository
    ) {
        this.habitRepository = habitRepository;
        this.categoryRepository = categoryRepository;
        this.trackerService = trackerService;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new habit for a user.
     *
     * <p>Business rules:</p>
     * <ul>
     *     <li>User id and request body must be valid.</li>
     *     <li>Name must be non-blank and unique per user.</li>
     *     <li>Category must exist and be owned by the user.</li>
     *     <li>If {@code dto.frequency} is {@code null}, the service defaults to {@link FrequencyOfHabit#DAILY}.</li>
     * </ul>
     *
     * @param userId the authenticated user's id
     * @param dto    the creation payload
     * @return the created habit entity
     * @throws ValidationException   if parameters are invalid (e.g. blank name, invalid ids, null body)
     * @throws ConflictException     if a habit with the same name already exists for the user
     * @throws NotFoundException     if the referenced category or user does not exist
     * @throws ForbiddenException    if the referenced category is not owned by the user
     * @throws PersistenceException  if persistence fails
     */
    public HabitEntity create(Long userId, HabitCreateDTO dto) {
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");
        if (dto == null) throw new ValidationException("Request body must not be null");

        String name = dto.getName() == null ? null : dto.getName().trim();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        log.info("Create habit name='{}' userId={}", name, userId);

        if (habitRepository.existsByNameAndUser_Id(name, userId)) {
            log.warn("Habit name conflict name='{}' userId={}", name, userId);
            throw new ConflictException("Habit name already exists");
        }

        Long categoryId = dto.getCategoryId();
        if (categoryId == null || categoryId <= 0) {
            throw new ValidationException("CategoryId must be valid");
        }

        CategoryEntity category = getCategoryForOwner(categoryId, userId);


        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        HabitEntity habit = new HabitEntity();
        habit.setUser(user);
        habit.setName(name);
        habit.setCategory(category);

        FrequencyOfHabit freq = dto.getFrequency() != null ? dto.getFrequency() : FrequencyOfHabit.DAILY;
        habit.setFrequency(freq);

        try {
            HabitEntity saved = habitRepository.save(habit);
            log.info("Created habitId={} userId={}", saved.getId(), userId);
            return saved;
        } catch (Exception e) {
            log.error("Failed to create habit name='{}' userId={}: {}", name, userId, e.getMessage());
            throw new PersistenceException("Failed to create habit", e);
        }

    }

    /**
     * Loads a habit by id and verifies ownership for the given user.
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @return the owned habit entity
     * @throws ValidationException if ids are invalid
     * @throws NotFoundException   if the habit does not exist for the given user
     */
    public HabitEntity getByIdForOwner(Long habitId, Long userId) {
        if (habitId == null || habitId <= 0) throw new ValidationException("HabitId must be valid");
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");

        log.debug("Load habitId={} for owner userId={}", habitId, userId);

        return habitRepository.findByIdAndUser_Id(habitId, userId)
                .orElseThrow(() -> new NotFoundException("Habit " + habitId + " not found"));
    }

    /**
     * Returns all habits for a user and sets {@code doneForToday} for each habit.
     *
     * @param userId the authenticated user's id
     * @return list of habits (may be empty)
     * @throws ValidationException if {@code userId} is invalid
     */
    public List<HabitEntity> getAllForUser(Long userId) {
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");

        log.debug("Load all habits userId={}", userId);

        List<HabitEntity> habits = habitRepository.findAllByUser_Id(userId);

        if (habits != null) {
            for (HabitEntity h : habits) {
                if (h != null) {
                    h.setDoneForToday(trackerService.isHabitDone(h));
                }
            }
        }

        return habits;
    }

    /**
     * Deletes a habit owned by a user.
     *
     * @param habitId the habit id
     * @param userId  the authenticated user's id
     * @throws ValidationException  if ids are invalid (validated during lookup)
     * @throws NotFoundException    if the habit does not exist for the given user
     * @throws PersistenceException if deletion fails
     */
    public void delete(Long habitId, Long userId) {
        log.info("Delete habitId={} userId={}", habitId, userId);

        HabitEntity habit = getByIdForOwner(habitId, userId);

        try {
            habitRepository.delete(habit);
            log.info("Deleted habitId={} userId={} -> ok", habitId, userId);
        } catch (Exception e) {
            log.error("Failed to delete habitId={} userId={}: {}", habitId, userId, e.getMessage());
            throw new PersistenceException("Failed to delete habit " + habitId, e);
        }
    }

    /**
     * Returns all habits for a user in a given category and sets {@code doneForToday} for each habit.
     *
     * @param userId     the authenticated user's id
     * @param categoryId the category id used for filtering
     * @return list of habits in the category (may be empty)
     * @throws ValidationException if ids are invalid
     * @throws NotFoundException   if the category does not exist
     * @throws ForbiddenException  if the category is not owned by the user
     */
    public List<HabitEntity> getAllForUserByCategory(Long userId, Long categoryId) {
        if (userId == null || userId <= 0) throw new ValidationException("UserId must be valid");
        if (categoryId == null || categoryId <= 0) throw new ValidationException("CategoryId must be valid");

        log.debug("Load habits by category categoryId={} userId={}", categoryId, userId);

        CategoryEntity category = getCategoryForOwner(categoryId, userId);


        List<HabitEntity> habits = habitRepository.findAllByUser_IdAndCategory_Id(userId, categoryId);

        if (habits != null) {
            for (HabitEntity h : habits) {
                if (h != null) {
                    h.setDoneForToday(trackerService.isHabitDone(h));
                }
            }
        }

        return habits;
    }

    /**
     * Loads a category by id and verifies that it is owned by the given user.
     *
     * @param categoryId the category id
     * @param userId     the authenticated user's id
     * @return the owned category entity
     * @throws NotFoundException  if the category does not exist
     * @throws ForbiddenException if the category is not owned by the user
     */
    private CategoryEntity getCategoryForOwner(Long categoryId, Long userId) {
        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category " + categoryId + " not found"));

        if (category.getUser() == null
                || category.getUser().getId() == null
                || !Objects.equals(category.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of category " + categoryId);
        }

        return category;
    }

}
