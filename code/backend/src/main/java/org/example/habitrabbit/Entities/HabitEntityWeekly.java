package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Persistence entity representing a habit.
 * This entity stores the core configuration of a habit, its categorization,
 * ownership, and a history of its completions (trackers).
 */
@Entity
@DiscriminatorValue("Weekly")
@Getter
@Setter
public class HabitEntityWeekly extends HabitEntity {
    @Override
    public boolean isDone() {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);

        // Return true if any tracker completingDate is on or after the start of this week
        return getTrackers().stream()
                .map(TrackerEntity::getCompletingDate)
                .anyMatch(date -> !date.isBefore(startOfWeek));
    }

    @Override
    public FrequencyOfHabit getType() {
        return FrequencyOfHabit.WEEKLY;
    }
}