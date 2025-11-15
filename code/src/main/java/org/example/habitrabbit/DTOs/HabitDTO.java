package org.example.habitrabbit.DTOs;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitDTO {
    private Long id;
    private String name;
    private String description;
    private String category;
}
