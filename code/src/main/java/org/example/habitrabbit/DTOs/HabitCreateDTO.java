package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.Entities.FrequencyOfHabit;

@Getter @Setter
public class HabitCreateDTO {
    @NotBlank
    private String name;

    @NotNull
    private Long categoryId;

    private FrequencyOfHabit frequency;

    public HabitCreateDTO(String name, Long categoryId, FrequencyOfHabit frequency) {
        this.name = name;
        this.categoryId = categoryId;
        this.frequency = frequency;
    }

}

