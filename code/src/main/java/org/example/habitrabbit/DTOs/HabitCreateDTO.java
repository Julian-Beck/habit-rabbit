package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class HabitCreateDTO {
    @NotBlank
    private String name;

    // optional:
    private String description;

    @NotNull
    private Long categoryId;
}

