package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // Category gehört User? (für Service/Validation)
    Optional<CategoryEntity> findByIdAndUser_Id(Long categoryId, Long userId);

    // Für CategoryService.create() (unique pro User)
    boolean existsByNameAndUser_Id(String name, Long userId);

    // Kategorien für User laden (kein Optional)
    List<CategoryEntity> findAllByUser_Id(Long userId);

    // optional: wenn man es irgendwo noch braucht
    Optional<CategoryEntity> findByName(String name);
}
