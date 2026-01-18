package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;



@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Optional<CategoryEntity> findCategoryById(long id) {
        return categoryRepository.findById(id);
    }

    public Optional<CategoryEntity> findCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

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

    public Set<CategoryEntity> getAllCategoriesForUser(long userId) {
        List<CategoryEntity> category = categoryRepository.findAllByUser_Id(userId);

        return category.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }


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


    public CategoryEntity delete(long categoryId, long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        categoryRepository.delete(entity);
        return entity;
    }

    public CategoryEntity getByIdForOwner(Long categoryId, Long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden");
        }

        return entity;
    }
}
