package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

public class UpdateCategoryDTO {
    @Getter
    @Setter
    private String oldName;
    @Getter
    @Setter
    private String newName;

    public UpdateCategoryDTO() {}

    public UpdateCategoryDTO(String oldName, String newName) {
        this.oldName = oldName;
        this.newName = newName;
    }

    public String getName() {
        return newName;
    }
}
