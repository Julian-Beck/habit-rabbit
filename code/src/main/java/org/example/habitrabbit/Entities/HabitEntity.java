package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "habit")
public class HabitEntity {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long habitId;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private String description;

    // private Category category

    public HabitEntity() { }

    public HabitEntity(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
