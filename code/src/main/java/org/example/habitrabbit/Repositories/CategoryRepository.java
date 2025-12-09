package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findById(Long categoryId);
    Optional<CategoryEntity> findByName(String name);
    Optional<List<CategoryEntity>> findAllByUser_id(Long userId);
}
