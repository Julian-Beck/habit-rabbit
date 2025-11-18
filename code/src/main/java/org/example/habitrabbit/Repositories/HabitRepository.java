package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HabitRepository extends JpaRepository<HabitEntity, Long> {
    Optional<HabitEntity> findById(long habitId);
    HabitEntity save(HabitEntity habitEntity);

    List<HabitEntity> findByUser_Id(Long userId);
}
