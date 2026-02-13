package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for managing categories.
 * Provides functionality to create, update, delete, and retrieve category information.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Retrieves a category by its unique identifier.
     *
     * @param id the ID of the category to find
     * @return an Optional containing the CategoryEntity if found, or empty otherwise
     */
    public Optional<CategoryEntity> findCategoryById(long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Retrieves a category by its name.
     *
     * @param name the name of the category to find
     * @return an Optional containing the CategoryEntity if found, or empty otherwise
     */
    public Optional<CategoryEntity> findCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    /**
     * Updates an existing category's name.
     *
     * @param categoryId the ID of the category to update
     * @param dto        the data transfer object containing the new name
     * @param userId     the ID of the user requesting the update (must be the owner)
     * @return the updated CategoryEntity
     * @throws RuntimeException if the category is not found, user is unauthorized, or name is blank
     */
    public CategoryEntity update(Long categoryId, CategoryUpdateDTO dto, Long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new RuntimeException("Name must not be blank");
        }
        entity.setName(dto.getName().trim());
        return categoryRepository.save(entity);
    }

    /**
     * Retrieves all categories associated with a specific user.
     *
     * @param userId the ID of the user whose categories are to be retrieved
     * @return a Set of CategoryEntity objects belonging to the user
     */
    public Set<CategoryEntity> getAllCategoriesForUser(long userId) {
        List<CategoryEntity> category = categoryRepository.findAllByUser_Id(userId);

        return category.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * Creates a new category for a user.
     *
     * @param name   the name of the new category
     * @param userId the ID of the user who will own the category
     * @return the persisted CategoryEntity
     * @throws RuntimeException if the name is blank or already exists for the user
     */
    public CategoryEntity create(String name, long userId) {
        String trimmed = name == null ? null : name.trim();
        if (trimmed == null || trimmed.isBlank()) {
            throw new RuntimeException("Name must not be blank");
        }

        if (categoryRepository.existsByNameAndUser_Id(trimmed, userId)) {
            throw new RuntimeException("Category name already exists");
        }

        CategoryEntity category = new CategoryEntity(trimmed, userId);
        return categoryRepository.save(category);
    }

    /**
     * Deletes a category if it belongs to the specified user.
     *
     * @param categoryId the ID of the category to delete
     * @param userId     the ID of the user requesting deletion (must be the owner)
     * @throws RuntimeException if the category is not found or user is unauthorized
     */
    public void delete(long categoryId, long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        categoryRepository.delete(entity);
    }

    /**
     * Retrieves a category by ID and verifies that the requesting user is the owner.
     *
     * @param categoryId the ID of the category to retrieve
     * @param userId     the ID of the user requesting access
     * @return the CategoryEntity
     * @throws RuntimeException if the category is not found or access is forbidden
     */
    public CategoryEntity getByIdForOwner(Long categoryId, Long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        return entity;
    }
}
