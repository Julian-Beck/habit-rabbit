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

    public CategoryEntity update(Long id, CategoryUpdateDTO dto) {
        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(id)));

        if (dto.getName() != null) entity.setName(dto.getName());

        return categoryRepository.save(entity);
    }

    public Set<CategoryEntity> getAllCategoriesForUser(Long userId) {
        List<CategoryEntity> category = categoryRepository.findAllByUser_id(userId).get();

        return category.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

}
