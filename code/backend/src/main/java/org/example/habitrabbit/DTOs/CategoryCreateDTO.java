package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a new habit category.
 * This class is used to encapsulate the incoming request data when a user
 * wants to define a new category (e.g. "Health", "Work").
 */
@Getter
@Setter
public class CategoryCreateDTO {
    @NotBlank
    private String name;
}

