package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for updating an existing habit category.
 * This class captures the new details provided by the user to modify
 * a category that already exists in the system.
 */
@Setter
@Getter
public class CategoryUpdateDTO {
    @NotBlank
    private String name;

}
