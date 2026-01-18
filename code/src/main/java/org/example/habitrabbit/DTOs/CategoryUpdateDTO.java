package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Setter
@Getter
public class CategoryUpdateDTO {
    @NotBlank
    private String name;

}
