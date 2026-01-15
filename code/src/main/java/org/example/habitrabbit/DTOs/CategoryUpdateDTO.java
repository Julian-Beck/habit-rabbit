package org.example.habitrabbit.DTOs;

import lombok.Getter;
import lombok.Setter;

public class CategoryUpdateDTO {
    @Getter
    @Setter
    private String newName;

    public CategoryUpdateDTO() {}

    public CategoryUpdateDTO(String newName) {
        this.newName = newName;
    }

    public String getName() {
        return newName;
    }
}
