package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateDTO {

    @Size(max = 255)
    private String description;
}
