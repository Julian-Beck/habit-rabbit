package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for password update requests.
 * This class carries both the current (old) password for verification
 * and the new password to be set, ensuring a secure change process.
 */
@Getter
@Setter
public class UpdatePasswordDTO {
    private String oldPassword;
    private String newPassword;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UpdatePasswordDTO() {}

    /**
     * Constructs an UpdatePasswordDTO with specific old and new password values.
     *
     * @param oldPassword the current password for authentication
     * @param newPassword the new password to be applied
     */
    public UpdatePasswordDTO(String oldPassword, String newPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }
}
