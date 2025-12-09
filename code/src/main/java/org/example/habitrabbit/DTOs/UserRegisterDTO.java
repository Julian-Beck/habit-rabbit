package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
@JsonIgnoreProperties(ignoreUnknown = false)
@Getter
@Setter
public class UserRegisterDTO {
    private String username;
    private String password;
    private String description;

    public UserRegisterDTO() {}

    public UserRegisterDTO(String username, String password, String description) {
        this.username = username;
        this.password = password;
        this.description = description;
    }
}
