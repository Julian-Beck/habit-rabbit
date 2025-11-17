package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;

import java.util.Optional;

public interface CategoryRepository {
    Optional<CategoryEntity> findById(long id);
    Optional<CategoryEntity> findByName(String name);
    CategoryEntity save(CategoryEntity entity);
}
