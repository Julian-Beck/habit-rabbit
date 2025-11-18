package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface TrackerRepository extends JpaRepository<TrackerEntity, Long> {
    Optional<TrackerEntity> findById(Long id);
    TrackerEntity save(TrackerEntity trackerEntity);

    Optional<TrackerEntity> findByHabitAndCompletingDate(HabitEntity habit, LocalDate completingDate);
}
