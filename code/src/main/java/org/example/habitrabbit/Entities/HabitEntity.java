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

    private String Category; // eventuell später eigene category entity

    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    public HabitEntity() { }

    public HabitEntity(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
