package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateDTO {
    private String description;

    public UserUpdateDTO() {}

    public UserUpdateDTO(String description) {
        this.description = description;
    }
}
