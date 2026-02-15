package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object used for user login requests.
 *
 * <p>
 * Encapsulates the credentials provided by the client when attempting to authenticate.
 * Validation and authentication checks are performed in the service layer.
 * </p>
 */
@Getter
@Setter
public class UserLoginDTO {

    /**
     * Username of the user attempting to log in.
     */
    private String username;

    /**
     * Password of the user attempting to log in.
     */
    private String password;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserLoginDTO() {}

    /**
     * Constructs a new {@link UserLoginDTO}.
     *
     * @param username the user's username
     * @param password the user's password
     */
    public UserLoginDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
