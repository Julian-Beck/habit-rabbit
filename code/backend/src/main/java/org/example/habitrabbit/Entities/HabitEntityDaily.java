package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.Strategies.DailyStrategy;
import org.example.habitrabbit.Strategies.WeeklyStrategy;

import java.time.LocalDate;

/**
 * Persistence entity representing a habit.
 * This entity stores the core configuration of a habit, its categorization,
 * ownership, and a history of its completions (trackers).
 */
@Entity
@DiscriminatorValue("Daily")
@Getter
@Setter
public class HabitEntityDaily extends HabitEntity {
    @Override
    public boolean isDone() {
        return getTrackers().stream().anyMatch(tracker -> tracker.getCompletingDate().equals(LocalDate.now()));
    }

    @Override
    public FrequencyOfHabit getType() {
        return FrequencyOfHabit.DAILY;
    }
}
