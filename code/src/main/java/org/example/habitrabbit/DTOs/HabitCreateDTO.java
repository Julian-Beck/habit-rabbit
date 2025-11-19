package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = false)
@Getter
@Setter
public class HabitCreateDTO {
    private String name;
    private String description;
    private Long userId;
    private Long categoryId;

    public HabitCreateDTO() {}

    public HabitCreateDTO(String name, String description, Long userId, Long categoryId) {
        this.name = name;
        this.description = description;
        this.userId = userId;
        this.categoryId = categoryId;
    }

}
