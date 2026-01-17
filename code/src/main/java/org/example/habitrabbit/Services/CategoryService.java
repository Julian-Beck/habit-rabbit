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

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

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

        // Ownercheck erzwingen
        if (entity.getUser() == null || !Objects.equals(entity.getUser().getId(), userId)) {
            throw new RuntimeException("Forbidden"); // später: ForbiddenException
        }

        // Validation: Name muss vorhanden sein (dto sollte @NotBlank haben)
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new RuntimeException("Name must not be blank"); // später: BadRequestException
        }

        entity.setName(dto.getName().trim());
        return categoryRepository.save(entity);
    }

    public Set<CategoryEntity> getAllCategoriesForUser(long userId) {
        // besser: Repository gibt direkt List<CategoryEntity> zurück
        List<CategoryEntity> categories = categoryRepository.findAllByUser_id(userId)
                .orElse(List.of());

        return categories.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public CategoryEntity create(String name, long userId) {
        String trimmed = (name == null) ? null : name.trim();
        if (trimmed == null || trimmed.isBlank()) {
            throw new RuntimeException("Name must not be blank"); // später: BadRequestException
        }

        // unique pro user
        categoryRepository.findByNameAndUser_Id(trimmed, userId).ifPresent(existing -> {
            throw new RuntimeException("Category name already exists"); // später: ConflictException
        });

        CategoryEntity category = new CategoryEntity(trimmed, userId);
        return categoryRepository.save(category);
    }

    public CategoryEntity delete(long categoryId, long userId) {
        CategoryEntity entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category %d not found".formatted(categoryId)));

        // Ownercheck erzwingen
        if (entity.getUser() == null || entity.getUser().getId() != userId) {
            throw new RuntimeException("Forbidden"); // später: ForbiddenException
        }

        categoryRepository.delete(entity);
        return entity;
    }
}
