package org.example.habitrabbit.Entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class UserEntity {

    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Getter
    @Setter
    private String username;
    @Getter
    @Setter
    private String passwordHash;
    @Getter
    @Setter
    private String description;

    @OneToMany(mappedBy = "user", cascade =  CascadeType.ALL, orphanRemoval = true)
    private Set<HabitEntity> habits = new HashSet<>();

    public UserEntity() {
    }

    public UserEntity(String username, String passwordHash, String description) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.description = description;
    }

    public boolean addHabit(HabitEntity habit) {
        return habits.add(habit);
    }
}
