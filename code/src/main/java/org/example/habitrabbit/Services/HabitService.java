package org.example.habitrabbit.Services;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class HabitService {
    private final HabitRepository habitRepository;
    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    public void saveHabit(HabitEntity habitEntity) {
        habitRepository.save(habitEntity);
    }

    public Optional<HabitEntity> findHabitById(Long id) {
        return habitRepository.findById(id);
    }
}
