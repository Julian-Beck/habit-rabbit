package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for updating the user profile information.
 * This class is specifically designed for non-sensitive profile updates.
 */
@Getter
@Setter
public class UserUpdateDTO {
    private String description;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserUpdateDTO() {}

    /**
     * Constructs a UserUpdateDTO with a specific description.
     *
     * @param description the new profile description
     */
    public UserUpdateDTO(String description) {
        this.description = description;
    }
}
