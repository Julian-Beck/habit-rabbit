package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for user registration.
 * This class carries the necessary information to create a new user account,
 * including credentials and a personal description.
 */
@JsonIgnoreProperties(ignoreUnknown = false)
@Getter
@Setter
public class UserRegisterDTO {
    private String username;
    private String password;
    private String description;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserRegisterDTO() {}

    /**
     * Constructs a UserRegisterDTO with the specified details.
     *
     * @param username    the unique name of the user
     * @param password    the initial password
     * @param description a brief bio or description
     */
    public UserRegisterDTO(String username, String password, String description) {
        this.username = username;
        this.password = password;
        this.description = description;
    }
}
