package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object used for user registration requests.
 *
 * <p>
 * Encapsulates the data required to create a new user account (username, password, description).
 * The payload is treated strictly: unknown JSON properties are not ignored.
 * Validation and business rules are enforced in the service layer.
 * </p>
 */
@JsonIgnoreProperties(ignoreUnknown = false)
@Getter
@Setter
public class UserRegisterDTO {

    /**
     * Username of the new user.
     */
    private String username;

    /**
     * Initial password of the new user.
     */
    private String password;

    /**
     * Optional short description/bio of the new user.
     */
    private String description;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserRegisterDTO() {}

    /**
     * Constructs a new {@link UserRegisterDTO}.
     *
     * @param username    the desired username
     * @param password    the initial password
     * @param description a short description/bio (may be {@code null} depending on validation rules)
     */
    public UserRegisterDTO(String username, String password, String description) {
        this.username = username;
        this.password = password;
        this.description = description;
    }
}
