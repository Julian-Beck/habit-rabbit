package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CreateCategoryDTO;
import org.example.habitrabbit.DTOs.UpdateCategoryDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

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

    public CategoryEntity update(Long id, UpdateCategoryDTO dto) {
        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(id)));

        if (dto.getName() != null) entity.setName(dto.getName());

        return categoryRepository.save(entity);
    }
        //ab hier von Ronaldo
    public CategoryEntity create(CreateCategoryDTO dto, UserEntity user) {

        categoryRepository.findByName(dto.getName()).ifPresent(existing -> {
            throw new RuntimeException("Category name already exists");
        });

        CategoryEntity category = new CategoryEntity();
        category.setName(dto.getName());
        category.setUser(user);

        return categoryRepository.save(category);
    }

    public void delete(Long id) {

        CategoryEntity entity = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(id)));

        categoryRepository.delete(entity);
    }
}
