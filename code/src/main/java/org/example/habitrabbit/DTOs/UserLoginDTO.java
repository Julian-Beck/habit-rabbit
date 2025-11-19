package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserLoginDTO {
    private String name;
    private String password;

    public UserLoginDTO() {}

    public UserLoginDTO(String username, String password) {
        this.name = username;
        this.password = password;
    }
}
