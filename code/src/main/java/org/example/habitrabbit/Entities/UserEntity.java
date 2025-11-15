package org.example.habitrabbit.Entities;

import jakarta.persistence.*;

import java.util.Set;

@Entity
@Table(name = "user")
@Getter
@Setter
public class UserEntity {

    @Id
    private Long id;


    private String name;
    private String passwordHash;
    private String description;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<HabitEntity> habits = new HashSet<>();

}
