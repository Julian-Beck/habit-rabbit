package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.PersistenceException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service layer for managing {@link CategoryEntity} instances.
 *
 * <p>
 * Encapsulates validation, ownership checks and persistence operations for categories.
 * Throws domain-specific exceptions which are mapped to HTTP responses by the global exception handler.
 * </p>
 */
@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    /**
     * Creates a new {@code CategoryService}.
     *
     * @param categoryRepository repository for category persistence and queries
     */
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Loads a category by its id.
     *
     * @param id the category id
     * @return the category entity
     * @throws ValidationException if {@code id <= 0}
     * @throws NotFoundException   if the category does not exist
     */
    public CategoryEntity getById(long id) {
        if (id <= 0) throw new ValidationException("CategoryId must be valid");

        log.debug("Load category by id={}", id);

        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    /**
     * Loads a category by id and verifies that the given user is the owner.
     *
     * @param categoryId the category id
     * @param userId     the authenticated user's id
     * @return the owned category entity
     * @throws ValidationException if {@code categoryId <= 0} or {@code userId <= 0}
     * @throws NotFoundException   if the category does not exist
     * @throws ForbiddenException  if the category is not owned by the given user
     */
    public CategoryEntity getByIdForOwner(long categoryId, long userId) {
        if (categoryId <= 0) throw new ValidationException("CategoryId must be valid");
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        log.debug("Load categoryId={} for owner userId={}", categoryId, userId);

        CategoryEntity entity = getById(categoryId);

        if (entity.getUser() == null
                || entity.getUser().getId() == null
                || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of category " + categoryId);
        }

        return entity;
    }

    /**
     * Updates the name of a category owned by the given user.
     *
     * @param categoryId the category id
     * @param dto        the update payload (must contain a non-blank name)
     * @param userId     the authenticated user's id
     * @return the updated category entity
     * @throws ValidationException  if {@code userId <= 0} or the provided name is blank
     * @throws NotFoundException    if the category does not exist
     * @throws ForbiddenException   if the category is not owned by the given user
     * @throws PersistenceException if saving fails
     */
    public CategoryEntity update(long categoryId, CategoryUpdateDTO dto, long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        log.info("Update categoryId={} userId={}", categoryId, userId);

        CategoryEntity entity = getByIdForOwner(categoryId, userId);

        String trimmed = dto == null ? null : (dto.getName() == null ? null : dto.getName().trim());
        if (trimmed == null || trimmed.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        entity.setName(trimmed);

        try {
            CategoryEntity saved = categoryRepository.save(entity);
            log.info("Updated categoryId={} userId={} -> ok", categoryId, userId);
            return saved;
        } catch (Exception e) {
            log.error("Failed to update categoryId={} userId={}: {}", categoryId, userId, e.getMessage());
            throw new PersistenceException("Failed to update category " + categoryId, e);
        }

    }

    /**
     * Returns all categories belonging to a user.
     *
     * <p>
     * Returned as a {@link Set}; duplicates are removed and {@code null} entries are filtered out.
     * </p>
     *
     * @param userId the authenticated user's id
     * @return a set of categories (may be empty)
     * @throws ValidationException if {@code userId <= 0}
     */
    public Set<CategoryEntity> getAllCategoriesForUser(long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        log.debug("Load all categories for userId={}", userId);

        List<CategoryEntity> categories = categoryRepository.findAllByUser_Id(userId);

        return categories.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * Creates a new category for the given user.
     *
     * @param name   the category name
     * @param userId the authenticated user's id
     * @return the created category entity
     * @throws ValidationException  if {@code userId <= 0} or {@code name} is blank
     * @throws ConflictException    if a category with the same name already exists for the user
     * @throws PersistenceException if saving fails
     */
    public CategoryEntity create(String name, long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        String trimmed = name == null ? null : name.trim();
        if (trimmed == null || trimmed.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        log.info("Create category name='{}' userId={}", trimmed, userId);

        if (categoryRepository.existsByNameAndUser_Id(trimmed, userId)) {
            throw new ConflictException("Category name already exists");
        }

        CategoryEntity category = new CategoryEntity(trimmed, userId);

        try {
            CategoryEntity saved = categoryRepository.save(category);
            log.info("Created categoryId={} userId={}", saved.getId(), userId);
            return saved;
        } catch (Exception e) {
            log.error("Failed to create category name='{}' userId={}: {}", trimmed, userId, e.getMessage());
            throw new PersistenceException("Failed to create category", e);
        }

    }

    /**
     * Deletes a category owned by the given user.
     *
     * @param categoryId the category id
     * @param userId     the authenticated user's id
     * @throws ValidationException  if {@code userId <= 0} (category id is validated during lookup)
     * @throws NotFoundException    if the category does not exist
     * @throws ForbiddenException   if the category is not owned by the given user
     * @throws PersistenceException if deletion fails
     */
    public void delete(long categoryId, long userId) {
        if (userId <= 0) throw new ValidationException("UserId must be valid");

        log.info("Delete categoryId={} userId={}", categoryId, userId);

        CategoryEntity entity = getByIdForOwner(categoryId, userId);

        try {
            categoryRepository.delete(entity);
            log.info("Deleted categoryId={} userId={} -> ok", categoryId, userId);
        } catch (Exception e) {
            log.error("Failed to delete categoryId={} userId={}: {}", categoryId, userId, e.getMessage());
            throw new PersistenceException("Failed to delete category " + categoryId, e);
        }

    }
}
