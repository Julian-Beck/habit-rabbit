package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
@JsonIgnoreProperties(ignoreUnknown = false)
@Getter
@Setter
public class UserRegisterDTO {
    private String name;
    private String password;
    private String description;

    public UserRegisterDTO() {}

    public UserRegisterDTO(String username, String password, String description) {
        this.name = username;
        this.password = password;
        this.description = description;
    }
}
