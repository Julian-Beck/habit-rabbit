package org.example.habitrabbit.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
@JsonIgnoreProperties(ignoreUnknown = false)
public class RegisterDTO {
    @Getter
    @Setter
    private String username;
    @Getter
    @Setter
    private String password;
    @Getter
    @Setter
    private String description;

    public RegisterDTO() {}

    public RegisterDTO(String username, String password, String description) {
        this.username = username;
        this.password = password;
        this.description = description;
    }
}
