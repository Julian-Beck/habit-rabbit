package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object used for creating a new habit category.
 *
 * <p>
 * Encapsulates the request payload sent by the client when creating
 * a new category (e.g. "Health", "Work").
 * Validation is performed via Bean Validation annotations.
 * </p>
 */
@Getter
@Setter
public class CategoryCreateDTO {

    /**
     * Name of the new category.
     *
     * <p>
     * Must not be blank.
     * </p>
     */
    @NotBlank
    private String name;
}
