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

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserUpdateDTO() {}
}
