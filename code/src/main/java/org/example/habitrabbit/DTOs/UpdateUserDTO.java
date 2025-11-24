package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

public class UpdateUserDTO {

    @Getter
    @Setter
    private String cookie;
    @Getter
    @Setter
    private String description;


    public UpdateUserDTO() {}

    public UpdateUserDTO(String username, String password, String description) {
        this.description = description;
    }
}
