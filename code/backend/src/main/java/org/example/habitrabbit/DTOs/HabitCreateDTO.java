package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.Entities.FrequencyOfHabit;

/**
 * Data Transfer Object used for creating a new habit.
 *
 * <p>
 * Encapsulates the request payload sent by the client when creating a habit.
 * Validation is performed via Bean Validation annotations.
 * </p>
 */
@Getter
@Setter
public class HabitCreateDTO {

    /**
     * Name of the habit.
     *
     * <p>
     * Must not be blank.
     * </p>
     */
    @NotBlank
    private String name;

    /**
     * Identifier of the category this habit belongs to.
     *
     * <p>
     * Must reference an existing category owned by the user.
     * </p>
     */
    @NotNull
    private Long categoryId;

    /**
     * Recurrence frequency of the habit.
     *
     * <p>
     * Defines whether the habit is tracked daily, weekly, etc.
     * </p>
     */
    @NotNull
    private FrequencyOfHabit frequency;

    /**
     * Constructs a new {@link HabitCreateDTO}.
     *
     * <p>
     * Primarily used for manual instantiation (e.g. demo data creation).
     * </p>
     *
     * @param name       the name of the habit
     * @param categoryId the id of the associated category
     * @param frequency  the recurrence frequency
     */
    public HabitCreateDTO(String name, Long categoryId, FrequencyOfHabit frequency) {
        this.name = name;
        this.categoryId = categoryId;
        this.frequency = frequency;
    }
}
