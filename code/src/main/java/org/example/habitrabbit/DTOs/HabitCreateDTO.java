package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.Entities.FrequencyOfHabit;

/**
 * DTO for creating a new habit.
 * This class captures the essential information required to initialize a habit,
 * including its name, the associated category, and the frequency.
 */
@Getter
@Setter
public class HabitCreateDTO {
    @NotBlank
    private String name;

    @NotNull
    private Long categoryId;

    @NotNull
    private FrequencyOfHabit frequency;

    /**
     * Constructs a new HabitCreateDTO with all necessary fields.
     *
     * @param name       the name of the habit
     * @param categoryId the ID of the linked category
     * @param frequency  the recurrence frequency of the habit
     */
    public HabitCreateDTO(String name, Long categoryId, FrequencyOfHabit frequency) {
        this.name = name;
        this.categoryId = categoryId;
        this.frequency = frequency;
    }

}

