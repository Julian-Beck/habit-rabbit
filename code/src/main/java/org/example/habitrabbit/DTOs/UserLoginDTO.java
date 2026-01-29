package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;
/**
 * DTO for user login.
 * This class is used to encapsulate the incoming request data when a user
 * wants to log in to their account.
 */
@Getter
@Setter
public class UserLoginDTO {
    private String username;
    private String password;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UserLoginDTO() {}

    /**
     * Constructs an UserLoginDTO with username and password.
     *
     * @param username the users username
     * @param password the users password
     */
    public UserLoginDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
