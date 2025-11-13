package org.example.habitrabbit.DTOs;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = false)
public class HabitCreateDTO {
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private String description;
    @Getter
    @Setter
    private String user;

    public HabitCreateDTO() {}

    public HabitCreateDTO(String name, String description, String user) {
        this.name = name;
        this.description = description;
        this.user = user;
    }

}
