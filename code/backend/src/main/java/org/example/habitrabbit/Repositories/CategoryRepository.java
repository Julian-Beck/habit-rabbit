package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    List<CategoryEntity> findAllByUser_Id(Long userId);

    boolean existsByNameAndUser_Id(String name, Long userId);

    Optional<CategoryEntity> findByIdAndUser_Id(Long categoryId, Long userId);

    Optional<CategoryEntity> findByNameAndUser_Id(String name, Long userId);
}

