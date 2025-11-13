package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

public class UpdatePasswordDTO {
    @Getter
    @Setter
    private String cookie;
    @Getter
    @Setter
    private String oldPassword;
    @Getter
    @Setter
    private String newPassword;

    public UpdatePasswordDTO() {}

    public UpdatePasswordDTO(String cookie, String oldPassword, String newPassword) {
        this.cookie = cookie;
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }
}
