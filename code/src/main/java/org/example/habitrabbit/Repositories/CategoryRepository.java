package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
   // Optional<CategoryEntity> findById(Long id);  // unnoetig
    Optional<CategoryEntity> findByName(String name);
    //CategoryEntity save(CategoryEntity entity);   //unnoetig

}
