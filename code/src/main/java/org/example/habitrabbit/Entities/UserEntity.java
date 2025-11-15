package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String name;
    private String passwordHash;
    private String description;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<HabitEntity> habits = new HashSet<>();

}
