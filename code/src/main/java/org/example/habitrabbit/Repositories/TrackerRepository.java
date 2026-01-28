package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrackerRepository extends JpaRepository<TrackerEntity, Long> {
    Optional<TrackerEntity> findById(Long trackerId);

    // für daily habits --> sucht eintrag für genau das habit an genau dem tag
    Optional<TrackerEntity> findByHabitAndCompletingDate(HabitEntity habit, LocalDate completingDate);

    //für weekly habits --> zählt wie oft der habit nach einem datum erledigt wurde
    long countByHabitAndCompletingDateAfter(HabitEntity habit, LocalDate completingDate);

    //für deadline --> prüft ob eds überhaupt eintrag gibt
    boolean existsByHabit(HabitEntity habit);
}
