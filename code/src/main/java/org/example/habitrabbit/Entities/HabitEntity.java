package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "habits")
public class HabitEntity {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private String description;

     //später private Category category

    @Getter
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Getter
    @Setter
    private CategoryEntity category; //später private Category category

    public HabitEntity() { }

    public HabitEntity(String name, String description, UserEntity user) {
        this.name = name;
        this.description = description;
        this.user = user;
    }
}
