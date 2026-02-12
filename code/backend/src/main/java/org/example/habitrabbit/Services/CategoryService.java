package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Optional-Getter sind ok, aber nur wenn du sie intern nutzt.
    // Für Controller/Business-Flow lieber getByIdForOwner / NotFound werfen.
    public CategoryEntity getById(long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    public CategoryEntity getByIdForOwner(long categoryId, long userId) {
        CategoryEntity entity = getById(categoryId);

        if (entity.getUser() == null || entity.getUser().getId() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new ForbiddenException("Not owner of category " + categoryId);
        }

        return entity;
    }

    public CategoryEntity update(long categoryId, CategoryUpdateDTO dto, long userId) {
        CategoryEntity entity = getByIdForOwner(categoryId, userId);

        String trimmed = dto == null ? null : (dto.getName() == null ? null : dto.getName().trim());
        if (trimmed == null || trimmed.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        entity.setName(trimmed);

        try {
            return categoryRepository.save(entity);
        } catch (Exception e) {
            throw new PersistenceException("Failed to update category " + categoryId, e);
        }
    }

    public Set<CategoryEntity> getAllCategoriesForUser(long userId) {
        List<CategoryEntity> categories = categoryRepository.findAllByUser_Id(userId);

        return categories.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public CategoryEntity create(String name, long userId) {
        String trimmed = name == null ? null : name.trim();
        if (trimmed == null || trimmed.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }

        if (categoryRepository.existsByNameAndUser_Id(trimmed, userId)) {
            throw new ConflictException("Category name already exists");
        }

        CategoryEntity category = new CategoryEntity(trimmed, userId);

        try {
            return categoryRepository.save(category);
        } catch (Exception e) {
            throw new PersistenceException("Failed to create category", e);
        }
    }

    public void delete(long categoryId, long userId) {
        CategoryEntity entity = getByIdForOwner(categoryId, userId);

        try {
            categoryRepository.delete(entity);
        } catch (Exception e) {
            throw new PersistenceException("Failed to delete category " + categoryId, e);
        }
    }
}
