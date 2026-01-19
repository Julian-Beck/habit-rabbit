package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Long> {

    // owner-safe read
    Optional<HabitEntity> findByIdAndUser_Id(Long habitId, Long userId);

    // list for user (no Optional)
    List<HabitEntity> findAllByUser_Id(Long userId);

    // for sorting/filtering in frontend later
    List<HabitEntity> findAllByUser_IdAndCategory_Id(Long userId, Long categoryId);

    // uniqueness pro user (optional, aber empfehlenswert)
    boolean existsByNameAndUser_Id(String name, Long userId);
}
