package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object used for password update requests.
 *
 * <p>
 * Encapsulates the old password (for verification) and the new password
 * to be applied. Validation and security checks are performed in the service layer.
 * </p>
 */
@Getter
@Setter
public class UpdatePasswordDTO {

    /**
     * Current password of the user.
     */
    private String oldPassword;

    /**
     * New password to be set.
     */
    private String newPassword;

    /**
     * Default constructor required for JSON deserialization.
     */
    public UpdatePasswordDTO() {}

    /**
     * Constructs a new {@link UpdatePasswordDTO}.
     *
     * @param oldPassword the current password for verification
     * @param newPassword the new password to be applied
     */
    public UpdatePasswordDTO(String oldPassword, String newPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }
}
