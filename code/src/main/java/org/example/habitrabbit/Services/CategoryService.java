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

    public Optional<CategoryEntity> findCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    public Optional<CategoryEntity> findCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    public CategoryEntity update(Long categoryId, CategoryUpdateDTO dto, Long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        if (entity.getUser().getId()==userId && dto.getName() != null) entity.setName(dto.getName());

        return categoryRepository.save(entity);
    }

    public Set<CategoryEntity> getAllCategoriesForUser(Long userId) {
        List<CategoryEntity> category = categoryRepository.findAllByUser_id(userId).get();

        return category.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

        //ab hier von Ronaldo
    public CategoryEntity create(String name, long userId) {

        categoryRepository.findByName(name).ifPresent(existing -> {
            throw new RuntimeException("Category name already exists");
        });

        CategoryEntity category = new CategoryEntity(name, userId);

        return categoryRepository.save(category);
    }

    public CategoryEntity delete(Long id) {

        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(id)));

        categoryRepository.delete(entity);

        return entity;
    }
}
