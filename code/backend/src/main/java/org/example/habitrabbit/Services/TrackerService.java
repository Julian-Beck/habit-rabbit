package org.example.habitrabbit.Services;


import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Strategies.CertainDeadlineStrategy;
import org.example.habitrabbit.Strategies.DailyStrategy;
import org.example.habitrabbit.Strategies.TrackingStrategy;
import org.example.habitrabbit.Strategies.WeeklyStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class TrackerService {

    private final TrackerRepository trackerRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

//    private final Map<FrequencyOfHabit, TrackingStrategy> strategyMap = new HashMap<>();

    public TrackerService(TrackerRepository trackerRepository, HabitRepository habitRepository, UserRepository userRepository) {
        this.trackerRepository = trackerRepository;
        this.habitRepository = habitRepository;

//        strategyMap.put(FrequencyOfHabit.DAILY, new DailyStrategy());
//        strategyMap.put(FrequencyOfHabit.WEEKLY, new WeeklyStrategy());
//        strategyMap.put(FrequencyOfHabit.CERTAINDEADLINE, new CertainDeadlineStrategy());
        this.userRepository = userRepository;
    }
//    public boolean isHabitDone(HabitEntity habit) {
//       //richtige strategy holen anhand von frequency
//        TrackingStrategy strategy = strategyMap.get(habit.getFrequency());
//        if (strategy == null) {
//            return false;
//        }
//         return strategy.isDone(habit, trackerRepository);
//
//    }
public boolean isHabitDone(HabitEntity habit) {
    if (habit.getFrequency() == FrequencyOfHabit.DAILY) {
        return new DailyStrategy().isDone(habit, trackerRepository);
    } else if (habit.getFrequency() == FrequencyOfHabit.WEEKLY) {
        return new WeeklyStrategy().isDone(habit, trackerRepository);
    }

    return false;
}


    public Optional<TrackerEntity> markHabitAsDone(Long habitId, LocalDate date) {
        //check if habit exists
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return Optional.empty();
        }
        HabitEntity habit = habitOptional.get(); //habit exists
        //check if habit is already marked as done
        Optional<TrackerEntity> existingTracker = trackerRepository.findByHabitAndCompletingDate(habit, date);
        if (existingTracker.isPresent()) {
            return Optional.empty();

        }
        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);
        tracker.setCompletingDate(date);

        tracker.setUser(habit.getUser());
        trackerRepository.save(tracker);

        //save new entry in database and return
        return Optional.of(trackerRepository.save(tracker));
    }
    @Transactional
    public boolean markHabitAsNotDone(Long habitId, LocalDate date) {
        //check if habit exists
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();

        Optional<TrackerEntity> trackerToRemove = trackerRepository.findByHabitAndCompletingDate(habit, date);

        //if checked habit found --> delete
        if (trackerToRemove.isPresent()) {
            trackerRepository.delete(trackerToRemove.get());
            return true;
        }
        return false;

    }
    public boolean isHabitDoneOnDate(Long habitId, LocalDate date) {
        //helpermethod for status
        Optional<HabitEntity> habitOptional = habitRepository.findById(habitId);
        if (habitOptional.isEmpty()) {
            return false;
        }
        HabitEntity habit = habitOptional.get();
        return trackerRepository.findByHabitAndCompletingDate(habit, date).isPresent();
    }

    public long countAllDoneEntriesForUser(Long userId) {
        Optional<UserEntity> user = userRepository.findById(userId);
        return user.map(UserEntity::getTrackerCount).orElse(-1L);
    }
}
