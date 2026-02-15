package org.example.habitrabbit.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object used for updating an existing habit category.
 *
 * <p>
 * Encapsulates the request payload sent by the client when modifying
 * the name of a category.
 * Validation is performed via Bean Validation annotations.
 * </p>
 */
@Setter
@Getter
public class CategoryUpdateDTO {

    /**
     * Updated name of the category.
     *
     * <p>
     * Must not be blank.
     * </p>
     */
    @NotBlank
    private String name;
}
