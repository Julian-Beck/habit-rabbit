package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Long> {
    boolean existsByNameAndUser_Id(String name, Long userId);

    Optional<HabitEntity> findByIdAndUser_Id(Long habitId, Long userId);

    List<HabitEntity> findAllByUser_Id(Long userId);

}
