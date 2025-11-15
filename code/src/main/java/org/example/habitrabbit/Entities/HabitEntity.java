package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "habit")
@Getter
@Setter
public class HabitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long habitId;

    private String name;

    private String description;

    private String category //später private Category category

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    public HabitEntity() { }

    public HabitEntity(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
